package com.xhzb.nursing.service.impl;

import java.time.LocalDateTime;
import java.util.*;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.huaweicloud.sdk.iotda.v5.IoTDAClient;
import com.huaweicloud.sdk.iotda.v5.model.*;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.common.exception.base.BaseException;
import com.xhzb.common.utils.StringUtils;
import com.xhzb.common.utils.uuid.UUID;
import com.xhzb.nursing.constants.CacheConstants;
import com.xhzb.nursing.domain.dto.DeviceDto;
import com.xhzb.nursing.domain.vo.ProductVo;
import com.xhzb.nursing.util.DateTimeZoneConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.mapper.DeviceMapper;
import com.xhzb.nursing.domain.Device;
import com.xhzb.nursing.service.IDeviceService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 设备管理Service业务层处理
 *
 * @author ruoyi
 * @date 2026-07-18
 */
@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements IDeviceService {
    //    设备Mapper
    @Autowired
    private DeviceMapper deviceMapper;

    //    Redis缓存操作，用于存储和获取产品列表
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    //    华为云物联网IOT平台DA客户端，用于调用物联网平台的接口
    @Autowired
    private IoTDAClient client;

    /**
     * 查询设备管理
     *
     * @param id 设备管理主键
     * @return 设备管理
     */
    @Override
    public Device selectDeviceById(Long id) {
        return getById(id);
    }

    /**
     * 查询设备管理列表
     *
     * @param device 设备管理
     * @return 设备管理
     */
    @Override
    public List<Device> selectDeviceList(Device device) {
        return deviceMapper.selectDeviceList(device);
    }

    /**
     * 新增设备管理
     *
     * @param device 设备管理
     * @return 结果
     */
    @Override
    public int insertDevice(Device device) {
        return save(device) ? 1 : 0;
    }

    /**
     * 修改设备管理
     *
     * @param device 设备管理
     * @return 结果
     */
    @Override
    public int updateDevice(Device device) {
        return updateById(device) ? 1 : 0;
    }

    /**
     * 批量删除设备管理
     *
     * @param ids 需要删除的设备管理主键
     * @return 结果
     */
    @Override
    public int deleteDeviceByIds(Long[] ids) {
        return removeByIds(Arrays.asList(ids)) ? 1 : 0;
    }

    /**
     * 删除设备管理信息
     *
     * @param id 设备管理主键
     * @return 结果
     */
    @Override
    public int deleteDeviceById(Long id) {
        return removeById(id) ? 1 : 0;
    }

    /**
     * 同步产品列表
     */
    @Override
    public void syncProductList() {
        //请求参数
        ListProductsRequest listProductsRequest = new ListProductsRequest();
        //设置条数
        listProductsRequest.setLimit(50);
        //发起请求
        ListProductsResponse response = client.listProducts(listProductsRequest);
        if (response.getHttpStatusCode() != 200) {
            throw new BaseException("物联网接口 - 查询产品，同步失败");
        }
        //存储到redis
        redisTemplate.opsForValue().set(CacheConstants.IOT_ALL_PRODUCT_LIST, JSONUtil.toJsonStr(response.getProducts()));

    }

    @Override
    public List<ProductVo> productList() {
        //从redis中查询数据
        String jsonStr = redisTemplate.opsForValue().get(CacheConstants.IOT_ALL_PRODUCT_LIST);
        //如果数据为空，则返回一个空集合
        if (StringUtils.isEmpty(jsonStr)) {
            return Collections.emptyList();
        }
        //解析数据，并返回
        return JSONUtil.toList(jsonStr, ProductVo.class);
    }

    /**
     * 注册设备
     * 该方法用于处理设备注册的相关逻辑，包括设备名称和标识的唯一性检查，
     * <p>
     * 同一位置产品绑定检查，以及向IoT平台注册设备并本地保存设备信息。
     *
     * @param dto 设备数据传输对象，包含设备注册所需的所有信息
     */
    @Override
    public void registerDevice(DeviceDto dto) {
        // 判断设备名是否存在
        // 判断设备标识是否存在
        // 同一位置是否绑定了相同设备
        // 注册设备
        // 本地保存设备
        //判断设备名称是否存在，通过查询数据库检查设备名称是否已存在
        long count = count(Wrappers.<Device>lambdaQuery().eq(Device::getDeviceName, dto.getDeviceName()));
        if (count > 0) {
            throw new BaseException("设备名称已存在，请重新输入");
        }

        //判断设备标识是否存在，通过查询数据库检查设备标识码是否已存在
        count = count(Wrappers.<Device>lambdaQuery().eq(Device::getNodeId, dto.getNodeId()));
        if (count > 0) {
            throw new BaseException("设备标识码已存在，请重新输入");
        }

        //判断同一位置是否绑定了相同的产品，通过查询数据库检查同一位置是否已绑定相同产品
        count = count(Wrappers.<Device>lambdaQuery()
                .eq(Device::getProductKey, dto.getProductKey())
                .eq(Device::getBindingLocation, dto.getBindingLocation())
                .eq(Device::getLocationType, dto.getLocationType())
                .eq(dto.getPhysicalLocationType() != null, Device::getPhysicalLocationType, dto.getPhysicalLocationType()));
        if (count > 0) {
            throw new BaseException("该老人/位置已绑定该产品，请重新选择");
        }

        //注册设备--->IoT平台
        //请求参数
        AddDeviceRequest request = new AddDeviceRequest();
        // 请求体
        AddDevice body = new AddDevice();
        // 设置产品ID
        body.withProductId(dto.getProductKey());
        // 设置设备名称
        body.withDeviceName(dto.getDeviceName());
        // 设置设备标识码
        body.withNodeId(dto.getNodeId());
        //秘钥设置
        AuthInfo authInfo = new AuthInfo();
        // 生成随机秘钥
        String secret = UUID.randomUUID().toString().replaceAll("-", "");
        // 设置秘钥
        authInfo.withSecret(secret);
        // 设置认证信息
        body.setAuthInfo(authInfo);
        // 设置请求体
        request.setBody(body);
        //发起请求
        AddDeviceResponse response;
        try {
            //调用IoT平台注册设备接口
            response = client.addDevice(request);
        } catch (Exception e) {
            //捕获异常并打印堆栈信息
            e.printStackTrace();
            throw new BaseException("物联网接口 - 注册设备，调用失败");
        }
        //201表示注册成功
        if (response.getHttpStatusCode() != 201) {
            throw new BaseException("物联网调用接口addDevice失败，注册失败");
        }
        //本地保存设备
        //属性拷贝
        Device device = BeanUtil.toBean(dto, Device.class);
        //秘钥
        device.setSecret(secret);
        //设备id、设备绑定状态
        device.setIotId(response.getDeviceId());
        // 设备绑定状态
        save(device);
    }

    @Override
    /**
     * 查询物联网设备的服务属性
     * @param iotId 物联网设备的ID
     * @return AjaxResult 包含设备属性的Ajax结果对象
     */
    public AjaxResult queryServiceProperties(String iotId) {

        // 创建设备影子请求对象
        ShowDeviceShadowRequest request = new ShowDeviceShadowRequest();
        request.setDeviceId(iotId);
        // 调用客户端获取设备影子信息
        ShowDeviceShadowResponse response = client.showDeviceShadow(request);
        // 检查响应状态码，非200则抛出异常
        if (response.getHttpStatusCode() != 200) {
            throw new BaseException("物联网接口 - 查询设备影子，调用失败");
        }
        // 获取设备影子数据列表
        List<DeviceShadowData> shadow = response.getShadow();
        // 如果影子数据为空，返回空列表
        if (CollUtil.isEmpty(shadow)) {
            //             返回空列表
            return AjaxResult.success(Collections.emptyList());
        }
        //获取上报数据的reported （参考返回的json数据）
        DeviceShadowProperties reported = shadow.get(0).getReported();
        //把数据转换为JSONObject(map)，方便处理
        JSONObject jsonObject = JSONUtil.parseObj(reported.getProperties());
        //遍历数据，封装到list中
        List<Map<String, Object>> list = new ArrayList<>();
        //事件上报时间
        String eventTimeStr = reported.getEventTime();
        //把字符串转换为LocalDateTime
        LocalDateTime eventTimeLocalDateTime = LocalDateTimeUtil.parse(eventTimeStr, "yyyyMMdd'T'HHmmss'Z'");
        //时区转换
        LocalDateTime eventTime = DateTimeZoneConverter.utcToShanghai(eventTimeLocalDateTime);

        // k:属性标识，v:属性值
        jsonObject.forEach((k, v) -> {
            Map<String, Object> map = new HashMap<>();
            map.put("functionId", k);
            map.put("value", v);
            map.put("eventTime", eventTime);
            list.add(map);
        });

        //数据返回
        return AjaxResult.success(list);
    }

    /**
     * 查询产品详情
     * @param productKey 产品唯一标识
     * @return 返回产品服务能力列表的AjaxResult结果对象
     */
    @Override
    public AjaxResult queryProduct(String productKey) {
        //参数校验：检查productKey是否为空
        if(StringUtils.isEmpty(productKey)){
            throw new BaseException("请输入正确的参数");
        }
        //调用华为云物联网接口：创建查询请求对象
        ShowProductRequest showProductRequest = new ShowProductRequest();
        //设置产品标识
        showProductRequest.setProductId(productKey);
        //调用华为云物联网接口：创建客户端对象
        ShowProductResponse response;

        try {
        //执行查询操作：调用华为云API获取产品详情
            response = client.showProduct(showProductRequest);
        } catch (Exception e) {
        //异常处理：捕获并封装查询异常
            throw new BaseException("查询产品详情失败");
        }
        //获取产品服务能力列表：从响应中提取服务能力列表
        List<ServiceCapability> serviceCapabilities = response.getServiceCapabilities();
        if(CollUtil.isEmpty(serviceCapabilities)){
        //返回空列表：如果服务能力列表为空，返回成功但数据为空
            return AjaxResult.success(Collections.emptyList());
        }

    //返回成功结果：将服务能力列表封装后返回
        return AjaxResult.success(serviceCapabilities);
    }
}

