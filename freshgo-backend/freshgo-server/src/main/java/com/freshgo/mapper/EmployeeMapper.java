package com.freshgo.mapper;

import com.github.pagehelper.Page;
import com.freshgo.annotation.AutoFill;
import com.freshgo.dto.EmployeeEditPasswordDTO;
import com.freshgo.dto.EmployeePageQueryDTO;
import com.freshgo.entity.Employee;
import com.freshgo.enumeration.OperationType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

@Mapper
public interface EmployeeMapper {

    /**
     * 根据用户名查询员工
     * @param username
     * @return
     */
    @Select("select * from employee where username = #{username}")
    Employee getByUsername(String username);

    /**
     * 插入员工数据
     * @param employee
     */
    @AutoFill(value = OperationType.INSERT)
    @Insert("insert into employee (name, username, password, phone, sex, id_number, create_time, update_time, create_user, update_user, status) " +
            "values (#{name}, #{username}, #{password}, #{phone}, #{sex}, #{idNumber}, #{createTime}, #{updateTime}, #{createUser}, #{updateUser}, #{status})")
    void insert(Employee employee);

    /**
     * 分页查询
     * @param employeePageQueryDTO
     * @return
     */
    Page<Employee> pageQuery(EmployeePageQueryDTO employeePageQueryDTO);

    /**
     * 根据主键动态修改属性
     * @param employee
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(Employee employee);

    /**
     * 根据id查询员工信息
     * @param id
     * @return
     */
    @Select("select * from employee where id = #{id}")
    Employee getById(Long id);

    /**
     * 修改员工密码
     * @param employeeEditPasswordDTO
     */
    @AutoFill(value = OperationType.UPDATE)
    //@Update("update employee set password = #{newPassword} where id = #{empId} ")
    void updatePassword(EmployeeEditPasswordDTO employeeEditPasswordDTO);

    @Update("update employee set password = #{password}, update_time = #{updateTime}, " +
            "update_user = #{employeeId} where id = #{employeeId}")
    int updatePasswordHash(@Param("employeeId") Long employeeId,
                           @Param("password") String password,
                           @Param("updateTime") LocalDateTime updateTime);
}
