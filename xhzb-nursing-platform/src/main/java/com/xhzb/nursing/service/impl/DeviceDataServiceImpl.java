package com.xhzb.nursing.service.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xhzb.common.constant.Constants;
import com.xhzb.nursing.domain.Device;
import com.xhzb.nursing.service.IDeviceService;
import com.xhzb.nursing.util.DateTimeZoneConverter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import  com.xhzb.nursing.mapper.DeviceDataMapper;
import  com.xhzb.nursing.domain.DeviceData;
import  com.xhzb.nursing.service.IDeviceDataService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;

/**
 * 设备数据Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-09-21
 */
@Slf4j
@Service
public class DeviceDataServiceImpl extends ServiceImpl<DeviceDataMapper, DeviceData> implements IDeviceDataService
{
    @Autowired
    private DeviceDataMapper deviceDataMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate ;
    @Autowired
    private StringRedisTemplate redisTemplate ;
    /**
     * 查询设备数据
     * 
     * @param id 设备数据主键
     * @return 设备数据
     */
    @Override
    public DeviceData selectDeviceDataById(Long id)
    {
        return getById(id);
    }

    /**
     * 查询设备数据列表
     * 
     * @param deviceData 设备数据
     * @return 设备数据
     */
    @Override
    public List<DeviceData> selectDeviceDataList(DeviceData deviceData)
    {
        return deviceDataMapper.selectDeviceDataList(deviceData);
    }

    /**
     * 新增设备数据
     * 
     * @param deviceData 设备数据
     * @return 结果
     */
    @Override
    public int insertDeviceData(DeviceData deviceData)
    {
        return save(deviceData)? 1 : 0;
    }

    /**
     * 修改设备数据
     * 
     * @param deviceData 设备数据
     * @return 结果
     */
    @Override
    public int updateDeviceData(DeviceData deviceData)
    {
        return updateById(deviceData)? 1 : 0;
    }

    /**
     * 批量删除设备数据
     * 
     * @param ids 需要删除的设备数据主键
     * @return 结果
     */
    @Override
    public int deleteDeviceDataByIds(Long[] ids)
    {
        return removeByIds(Arrays.asList(ids))? 1 : 0;
    }

    /**
     * 删除设备数据信息
     * 
     * @param id 设备数据主键
     * @return 结果
     */
    @Override
    public int deleteDeviceDataById(Long id)
    {
        return removeById(id)? 1 : 0;
    }

    @Autowired
    private IDeviceService deviceService ;

    /**
     * 批量保存设备数据
      * @param contentStr
     */
    @Override
    public void batchSaveDataFromContentStr(String contentStr){
        // 从contentStr中解析出设备id 去查询设备
        JSONObject jsonObject = JSONUtil.parseObj(contentStr);
        String deviceId = jsonObject.getByPath("notify_data.header.device_id", String.class);
        LambdaQueryWrapper<Device> queryWrapper = new LambdaQueryWrapper<Device>()
                .eq(Device::getIotId, deviceId);
        Device device = deviceService.getOne(queryWrapper);
        if (device == null) {
            throw new RuntimeException("设备不存在");
        }

        // 解析数据的上报时间
        String eventTimeStr = jsonObject.get("event_time", String.class);
        // 转成日期----北京时间
        LocalDateTime activeTime = LocalDateTimeUtil.parse(eventTimeStr, "yyyyMMdd'T'HHmmss'Z'");
        //日期时区转换
        LocalDateTime alarmTime = DateTimeZoneConverter.utcToShanghai(activeTime);


        // 获取设备上报数据
        JSONObject properties = jsonObject.getByPath("notify_data.body.services[0].properties", JSONObject.class);

        List<DeviceData> deviceDataList = new ArrayList<>();
        for (String key : properties.keySet()) {
            DeviceData deviceData = BeanUtil.toBean(device, DeviceData.class);
            deviceData.setId(null); //如果不为空 会使用Device中的id
            deviceData.setAccessLocation(device.getBindingLocation());
            deviceData.setFunctionId(key);
            deviceData.setDataValue(properties.get(key).toString());
            deviceData.setAlarmTime(alarmTime);
            deviceDataList.add(deviceData);
        }

        //MyBatisplus自带的批量保存
        saveBatch(deviceDataList);
        stringRedisTemplate.opsForHash().put(Constants.IOT_DEVICE_DATA_HASH,device.getIotId(), JSONUtil.toJsonStr(deviceDataList));
    }

    /**
     * 处理设备上报数据
     * <p>
     * 解析AMQP消息中的JSON数据，提取device_id、properties、event_time，
     * 查询设备是否存在，若存在则批量保存设备上报的属性数据。
     *
     * @param contentStr AMQP消息内容JSON字符串
     */
    @Override
    public void processDeviceReport(String contentStr) {
        // 1. 解析JSON字符串为JSONObject对象
        JSONObject contentJson = JSONUtil.parseObj(contentStr);
        JSONObject notifyData = contentJson.getJSONObject("notify_data");
        if (notifyData == null) {
            log.warn("notify_data为空，跳过处理");
            return;
        }

        // 2. 提取device_id
        JSONObject header = notifyData.getJSONObject("header");
        if (header == null) {
            log.warn("header为空，跳过处理");
            return;
        }
        String deviceId = header.getStr("device_id");

        // 3. 提取body中的services
        JSONObject body = notifyData.getJSONObject("body");
        if (body == null) {
            log.warn("body为空，跳过处理");
            return;
        }
        List<JSONObject> services = body.getBeanList("services", JSONObject.class);
        if (services == null || services.isEmpty()) {
            log.warn("services为空，跳过处理");
            return;
        }

        // 4. 根据device_id查询设备，判断是否存在
        Device device = deviceService.getOne(
                Wrappers.<Device>lambdaQuery().eq(Device::getIotId, deviceId));
        if (device == null) {
            log.warn("设备不存在，device_id={}，跳过处理", deviceId);
            return;
        }

        // 5. 遍历services，批量保存properties中的数据
        List<DeviceData> dataList = new ArrayList<>();
        for (JSONObject service : services) {
            String eventTime = service.getStr("event_time");
            LocalDateTime alarmTime = parseEventTimeToBeijing(eventTime);

            JSONObject properties = service.getJSONObject("properties");
            if (properties == null || properties.isEmpty()) {
                log.warn("properties为空，device_id={}", deviceId);
                continue;
            }

            for (String propertyKey : properties.keySet()) {
                Object propertyValue = properties.get(propertyKey);

                DeviceData deviceData = new DeviceData();
                deviceData.setIotId(deviceId);
                deviceData.setDeviceName(device.getDeviceName());
                deviceData.setProductKey(device.getProductKey());
                deviceData.setProductName(device.getProductName());
                deviceData.setFunctionId(propertyKey);
                deviceData.setDataValue(String.valueOf(propertyValue));
                deviceData.setAlarmTime(alarmTime);
                deviceData.setAccessLocation(device.getBindingLocation());
                deviceData.setLocationType(device.getLocationType());
                deviceData.setPhysicalLocationType(device.getPhysicalLocationType());
                deviceData.setDeviceDescription(device.getDeviceDescription());

                dataList.add(deviceData);
            }
        }

        // 6. 批量保存到MySQL
        if (!dataList.isEmpty()) {
            saveBatch(dataList);
            log.info("设备数据上报保存成功，device_id={}，保存条数={}", deviceId, dataList.size());
            // 7. 将最新上报数据写入Redis Hash（大key固定，小key为设备iotId，每次上报覆盖为最新）
            redisTemplate.opsForHash().put(Constants.IOT_DEVICE_DATA_HASH, deviceId, JSONUtil.toJsonStr(dataList));
            log.info("设备数据上报保存成功，device_id={}，保存条数={}", deviceId, dataList.size());
        }
    }

    /**
     * 解析IoT平台事件时间字符串为北京时间
     * <p>
     * 输入格式: {@code yyyyMMdd'T'HHmmss'Z'} (UTC时间)
     * 输出: 北京时间 (UTC+8) LocalDateTime
     */
    private LocalDateTime parseEventTimeToBeijing(String eventTimeStr) {
        // 检查输入字符串是否为空或null
        if (eventTimeStr == null || eventTimeStr.isEmpty()) {
            // 如果为空或null，返回当前系统时间作为默认值
            return LocalDateTime.now();
        }
        // 创建日期时间格式化器，指定输入格式为yyyyMMdd'T'HHmmss'Z'
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");
        // 使用格式化器解析输入字符串为UTC时间
        LocalDateTime utcTime = LocalDateTime.parse(eventTimeStr, formatter);
        // 将UTC时间增加8小时转换为北京时间
        return utcTime.plusHours(8);
    }
}
