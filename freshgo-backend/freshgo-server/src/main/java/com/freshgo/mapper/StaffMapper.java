package com.freshgo.mapper;

import com.github.pagehelper.Page;
import com.freshgo.annotation.AutoFill;
import com.freshgo.dto.StaffEditPasswordDTO;
import com.freshgo.dto.StaffPageQueryDTO;
import com.freshgo.entity.Staff;
import com.freshgo.enumeration.OperationType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

@Mapper
public interface StaffMapper {

    /**
     * 根据用户名查询员工
     * @param username
     * @return
     */
    @Select("select * from employee where username = #{username}")
    Staff getByUsername(String username);

    /**
     * 插入员工数据
     * @param employee
     */
    @AutoFill(value = OperationType.INSERT)
    @Insert("insert into employee (name, username, password, phone, sex, id_number, create_time, update_time, create_user, update_user, status) " +
            "values (#{name}, #{username}, #{password}, #{phone}, #{sex}, #{idNumber}, #{createTime}, #{updateTime}, #{createUser}, #{updateUser}, #{status})")
    void insert(Staff employee);

    /**
     * 分页查询
     * @param employeePageQueryDTO
     * @return
     */
    Page<Staff> pageQuery(StaffPageQueryDTO employeePageQueryDTO);

    /**
     * 根据主键动态修改属性
     * @param employee
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(Staff employee);

    /**
     * 根据id查询员工信息
     * @param id
     * @return
     */
    @Select("select * from employee where id = #{id}")
    Staff getById(Long id);

    /**
     * 修改员工密码
     * @param employeeEditPasswordDTO
     */
    @AutoFill(value = OperationType.UPDATE)
    //@Update("update employee set password = #{newPassword} where id = #{empId} ")
    void updatePassword(StaffEditPasswordDTO employeeEditPasswordDTO);

    @Update("update employee set password = #{password}, update_time = #{updateTime}, " +
            "update_user = #{employeeId} where id = #{employeeId}")
    int updatePasswordHash(@Param("employeeId") Long employeeId,
                           @Param("password") String password,
                           @Param("updateTime") LocalDateTime updateTime);
}
