package com.xhzb.nursing.test;


import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.ParagraphPdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.core.io.InputStreamResource;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.List;

public class ETLTest {


    /**
     * 测试加载文本文件的方法
     * 使用TextReader读取指定文件并输出内容
     *
     * @throws FileNotFoundException 如果文件未找到则抛出此异常
     */
    @Test
    public void testLoadTex() throws FileNotFoundException {

        // 创建输入流资源对象，指向指定路径的文本文件
        InputStreamResource resource = new InputStreamResource(new FileInputStream("D:\\abc.txt"));
        // 使用资源对象创建TextReader实例
        TextReader textReader = new TextReader(resource);

        // 向自定义元数据中添加文件名信息
        textReader.getCustomMetadata().put("filename", "abc.txt");

        // 读取文件内容
        List<Document> documentList = textReader.read();
        for (Document document : documentList) {
            System.out.println(document.getFormattedContent());
        }
    }

    //读取PDF - 按页读取，一页抽取一个Document
    @Test
    public void testPDFByPage() throws FileNotFoundException {
        // 读取文件
        InputStreamResource resource = new InputStreamResource(new FileInputStream("D:\\护理员工工作手册.pdf"));
        // 创建PagePdfDocumentReader实例，并设置相关配置
        PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource,
                // 配置PDF读取器
                PdfDocumentReaderConfig.builder()
                        .withPageTopMargin(0) // 设置页眉边距
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.builder()// 创建文本格式化器
                                .withNumberOfTopTextLinesToDelete(0) // 删除页眉顶部的文本行数
                                /*
                                报表、合同、扫描 PDF 每页固定页眉：
                                    每页最上面 2 行是公司名称、页码、日期，属于无用干扰文本，会干扰向量化、检索。
                                    这时设置 .withNumberOfTopTextLinesToDelete(2)，自动丢掉每页前 2 行页眉。
                                    书本文档每页顶部是章节标题，想保留：传 0，顶部文字全部保留。
                                * */
                                .build())
                        .withPagesPerDocument(1) // 每个文档的页数
                        .build());

        System.out.println(pdfReader.read());
    }
    //读取PDF - 按段落读取，一个段落抽取一个Document
    @Test
    public void testPDFByParagraph() throws FileNotFoundException {
        // 读取文件
        InputStreamResource resource = new InputStreamResource(new FileInputStream("D:\\护理员工工作手册.pdf"));

        ParagraphPdfDocumentReader pdfReader = new ParagraphPdfDocumentReader(resource,
                PdfDocumentReaderConfig.builder()
                        .withPageTopMargin(0) // 设置页眉边距
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.builder()
                                .withNumberOfTopTextLinesToDelete(0) // 删除页眉顶部的文本行数
                                .build())
                        /*
                        withPagesPerDocument(1)：段落跨页合并阈值，和分页读取器含义完全不同
                            // 含义：单个逻辑段落最多覆盖连续多少页，超过就拆分新段落Document
                            // 设为1：如果某一段落跨2页，会拆成2个独立段落Document；
                            // 设为3：允许一段落跨最多3页，合并为同一个Document；
                            // 不是“一页一个Document”，是限制段落跨页范围
                        * */
                        .withPagesPerDocument(1) // 每个文档的页数
                        .build());

        System.out.println(pdfReader.read());
    }
}