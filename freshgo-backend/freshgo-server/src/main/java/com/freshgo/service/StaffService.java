package com.freshgo.service;

import com.freshgo.dto.StaffDTO;
import com.freshgo.dto.StaffEditPasswordDTO;
import com.freshgo.dto.StaffLoginDTO;
import com.freshgo.dto.StaffPageQueryDTO;
import com.freshgo.entity.Staff;
import com.freshgo.result.PageResult;
import com.freshgo.vo.StaffLoginVO;

public interface StaffService {

    /**
     * 员工登录
     * @param employeeLoginDTO
     * @return
     */
    StaffLoginVO login(StaffLoginDTO employeeLoginDTO);

    /**
     * 新增员工
     * @param employeeDTO
     */
    void save(StaffDTO employeeDTO);

    /**
     * 分页查询
     * @param employeePageQueryDTO
     * @return
     */
    PageResult pageQuery(StaffPageQueryDTO employeePageQueryDTO);

    /**
     * 启用禁用员工账号
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);

    /**
     * 根据id查询员工信息
     * @param id
     * @return
     */
    Staff getById(Long id);

    /**
     * 编辑员工信息
     * @param employeeDTO
     */
    void update(StaffDTO employeeDTO);


    /**
     * 修改密码
     * @param employeeEditPasswordDTO
     */
    void updatePassword(StaffEditPasswordDTO employeeEditPasswordDTO);
}
