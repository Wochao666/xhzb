package com.xhzb.nursing.service.impl;
import java.io.InputStream;
import java.util.List;

import org.springframework.core.io.InputStreamResource;
import cn.hutool.json.JSONUtil;
import com.xhzb.common.exception.base.BaseException;

import com.xhzb.common.utils.DateUtils;
import com.xhzb.oss.client.OSSAliyunFileStorageService;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.mapper.KnowledgeBaseMapper;
import com.xhzb.nursing.domain.KnowledgeBase;
import com.xhzb.nursing.service.IKnowledgeBaseService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import java.util.stream.Collectors;


/**
 * 知识库主Service业务层处理
 *
 * @author ruoyi
 * @date 2026-07-21
 */
@Slf4j
@Service
public class KnowledgeBaseServiceImpl extends ServiceImpl<KnowledgeBaseMapper, KnowledgeBase> implements IKnowledgeBaseService {
    @Autowired
    private KnowledgeBaseMapper knowledgeBaseMapper;
    // oss
    @Autowired
    private OSSAliyunFileStorageService ossAliyunFileStorageService;
    // 向量数据库
    @Autowired
    private VectorStore vectorStore;
    // 分块器
    @Autowired
    private TextSplitter textSplitter;

    /**
     * 查询知识库主
     *
     * @param id 知识库主主键
     * @return 知识库主
     */
    @Override
    public KnowledgeBase selectKnowledgeBaseById(Long id) {
        return getById(id);
    }

    /**
     * 新增知识库主
     * 该方法用于处理知识库的添加，包括文件下载、PDF解析、文本分块、向量化存储等操作

 *
     * @param knowledgeBase 知识库主实体，包含文档信息等
     * @return 结果
     */
    @Override
    public int insertKnowledgeBase(KnowledgeBase knowledgeBase) {
        //1. 下载文件，从 oss 下载  ，判空
        InputStream inputStream = ossAliyunFileStorageService.download(knowledgeBase.getDocumentUrl());
        if (inputStream == null){
            throw new BaseException("上传文件不存在");
        }
        //2. 读取pdf ，按页读取文档
        // 读取文件
        InputStreamResource resource = new InputStreamResource(inputStream);

        // 按页读取pdf
        PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource,
                PdfDocumentReaderConfig.builder()
                        .withPageTopMargin(0) // 设置页眉边距
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.builder()
                                .withNumberOfTopTextLinesToDelete(0) // 删除页眉顶部的文本行数
                                .build())
                        .withPagesPerDocument(1) // 每个文档的页数
                        .build());

        //3. 对pdf进行分块，拆分
        List<Document> documentList = textSplitter.split(pdfReader.read());
        //4.给每个文档添加文件名   ---  溯源
        documentList.forEach(document -> document.getMetadata().put("filename",knowledgeBase.getTitle()));
        //5. 获取所有文档id,存到remark里面，后面提供给删除用，删除向量库文档
        List<String> idList = documentList.stream()
                .map(Document::getId)
                .collect(Collectors.toList());
        //6. 分批次存到向量库，比如 一批10条
        int batchSize = 10;
        for (int i = 0; i < idList.size(); i += batchSize) {
            // 获取当前批次的文档列表
            List<Document> subList = documentList.subList(i, Math.min(i + batchSize, idList.size()));
            vectorStore.add(subList);
            log.info("已添加批次: {}, 数量: {}" ,(i / batchSize + 1) , subList.size());
        }
        //7. 知识库实体设置  createtime  remark
        knowledgeBase.setCreateTime(DateUtils.getNowDate());
        knowledgeBase.setRemark(JSONUtil.toJsonStr(idList));
        return save(knowledgeBase) ? 1 : 0;
    }
    /**
     * 查询知识库主列表
     *
     * @param knowledgeBase 知识库主
     * @return 知识库主
     */
    @Override
    public List<KnowledgeBase> selectKnowledgeBaseList(KnowledgeBase knowledgeBase) {
        return knowledgeBaseMapper.selectKnowledgeBaseList(knowledgeBase);
    }


    /**
     * 修改知识库主
     *
     * @param knowledgeBase 知识库主
     * @return 结果
     */
    @Override
    public int updateKnowledgeBase(KnowledgeBase knowledgeBase) {
        return updateById(knowledgeBase) ? 1 : 0;
    }

    /**
     * 批量删除知识库主
     *
     * @param ids 需要删除的知识库主主键
     * @return 结果
     */
    @Override
    public int deleteKnowledgeBaseByIds(Long[] ids) {
        return removeByIds(Arrays.asList(ids)) ? 1 : 0;
    }

    /**
     * 删除知识库主信息
     *
     * @param id 知识库主主键
     * @return 结果
     */
    @Override
    public int deleteKnowledgeBaseById(Long id) {
        //1. 根据id 查询知识库信息  --- 要删向量库的数据，而向量库的id列表是存在 remark，所以要查出来
        KnowledgeBase knowledgeBase = getById(id);
        //2. 判空，如果为空就报错
        if (knowledgeBase == null) {
            throw new BaseException("知识库不存在");
        }
        String jsonStr = knowledgeBase.getRemark();
        // json字符串  -》 List<String>
        List<String> ids = JSONUtil.toList(jsonStr, String.class);
        //3. 删除向量库的文档 -- 需要一个文档id列表
        vectorStore.delete(ids);
        //4. 删除oss的文档
        ossAliyunFileStorageService.delete(knowledgeBase.getDocumentUrl());
        //5. 删除数据库的记录
        return removeById(id) ? 1 : 0;
    }

}
