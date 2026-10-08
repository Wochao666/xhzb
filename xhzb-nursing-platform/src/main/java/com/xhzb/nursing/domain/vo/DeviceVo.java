package com.xhzb.nursing.domain.vo;

import com.xhzb.nursing.domain.DeviceData;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 房间/床位绑定的智能设备VO
 *
 * @author ruoyi
 * @date 2026-09-23
 */
@Data
@Schema(description = "智能设备VO")
public class DeviceVo {

    /** 设备主键id */
    @Schema(title = "设备主键id")
    private Long id;

    /** 物联网设备ID */
    @Schema(title = "物联网设备ID")
    private String iotId;

    /** 设备名称 */
    @Schema(title = "设备名称")
    private String deviceName;

    /** 产品key */
    @Schema(title = "产品key")
    private String productKey;

    /** 产品名称 */
    @Schema(title = "产品名称")
    private String productName;

    /** 设备最新上报数据 */
    @Schema(title = "设备最新上报数据")
    private List<DeviceData> deviceDataVos;
}