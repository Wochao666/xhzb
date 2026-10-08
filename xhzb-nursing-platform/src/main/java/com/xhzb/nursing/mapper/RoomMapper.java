package com.xhzb.nursing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xhzb.nursing.domain.Room;
import com.xhzb.nursing.domain.vo.DeviceVo;
import com.xhzb.nursing.domain.vo.RoomVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 房间Mapper接口
 * 
 * @author ruoyi
 * @date 2025-03-28
 */
@Mapper
public interface RoomMapper extends BaseMapper<Room>
{
    /**
     * 查询房间
     * 
     * @param id 房间主键
     * @return 房间
     */
    public Room selectRoomById(Long id);

    /**
     * 查询房间列表
     * 
     * @param room 房间
     * @return 房间集合
     */
    public List<Room> selectRoomList(Room room);

    /**
     * 新增房间
     * 
     * @param room 房间
     * @return 结果
     */
    public int insertRoom(Room room);

    /**
     * 修改房间
     * 
     * @param room 房间
     * @return 结果
     */
    public int updateRoom(Room room);

    /**
     * 删除房间
     * 
     * @param id 房间主键
     * @return 结果
     */
    public int deleteRoomById(Long id);

    /**
     * 批量删除房间
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteRoomByIds(Long[] ids);

    List<RoomVo> selectByFloorId(Long floorId);

    List<RoomVo> selectByFloorIdWithNur(Long floorId);
    /**
     * 根据房间id查询房间价格信息
     * @param id
     * @return
     */
    RoomVo getRoomById(Long id);

/**
 * 根据楼层ID获取该楼层下所有包含设备的房间信息
 *
 * @param floorId 楼层ID，用于标识特定的楼层
 * @return List<RoomVo> 返回包含设备信息的房间列表，每个房间封装为RoomVo对象
 */
    List<RoomVo> getRoomsWithDeviceByFloorId(Long floorId);


    /**
     * 根据楼层ID查询房间及绑定的智能设备、床位及老人、床位绑定的设备
     * 只返回存在设备（房间设备或床位设备）的房间
     *
     * @param floorId 楼层ID
     * @return 房间VO列表
     */
    List<RoomVo> selectByFloorIdWithDevice(Long floorId);

    /**
     * 根据房间ID查询房间绑定的智能设备
     *
     * @param roomId 房间ID
     * @return 设备VO列表
     */
    List<DeviceVo> selectDeviceByRoomId(Long roomId);

    /**
     * 根据床位ID查询床位绑定的智能设备
     *
     * @param bedId 床位ID
     * @return 设备VO列表
     */
    List<DeviceVo> selectDeviceByBedId(Long bedId);
}
