package com.xhzb.nursing.service;

import java.util.List;

import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.nursing.domain.Device;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xhzb.nursing.domain.dto.DeviceDto;
import com.xhzb.nursing.domain.vo.ProductVo;

/**
 * 设备管理Service接口
 * 
 * @author ruoyi
 * @date 2026-07-18
 */
public interface IDeviceService extends IService<Device>
{
    /**
     * 查询设备管理
     * 
     * @param id 设备管理主键
     * @return 设备管理
     */
    public Device selectDeviceById(Long id);

    /**
     * 查询设备管理列表
     * 
     * @param device 设备管理
     * @return 设备管理集合
     */
    public List<Device> selectDeviceList(Device device);

    /**
     * 新增设备管理
     * 
     * @param device 设备管理
     * @return 结果
     */
    public int insertDevice(Device device);

    /**
     * 修改设备管理
     * 
     * @param device 设备管理
     * @return 结果
     */
    public int updateDevice(Device device);

    /**
     * 批量删除设备管理
     * 
     * @param ids 需要删除的设备管理主键集合
     * @return 结果
     */
    public int deleteDeviceByIds(Long[] ids);

    /**
     * 删除设备管理信息
     * 
     * @param id 设备管理主键
     * @return 结果
     */
    public int deleteDeviceById(Long id);
    /**
     * 从物联网平台同步产品列表
     */
    void syncProductList();
    /**
     * 获取产品列表
      * @return 产品列表
     */
    List<ProductVo> productList();
    /**
     * 注册设备
     * @param deviceDto
     */
    void registerDevice(DeviceDto deviceDto);

    /**
     * 查询设备上报数据
     * @param iotId
     * @return
     */
    AjaxResult queryServiceProperties(String iotId);

/**
 * 根据产品关键字查询产品信息
 * 
 * @param productKey 产品关键字，用于唯一标识一个产品
 * @return 返回一个AjaxResult对象，包含查询结果信息
 *         - 成功时：包含产品详细信息
 *         - 失败时：包含错误信息和状态码
 */
    AjaxResult queryProduct(String productKey);
}
