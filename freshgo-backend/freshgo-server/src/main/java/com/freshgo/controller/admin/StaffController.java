package com.freshgo.controller.admin;

import com.freshgo.annotation.RequireRole;
import com.freshgo.constant.JwtClaimsConstant;
import com.freshgo.dto.StaffDTO;
import com.freshgo.dto.StaffEditPasswordDTO;
import com.freshgo.dto.StaffLoginDTO;
import com.freshgo.dto.StaffPageQueryDTO;
import com.freshgo.entity.Staff;
import com.freshgo.enumeration.RoleType;
import com.freshgo.properties.JwtProperties;
import com.freshgo.result.PageResult;
import com.freshgo.result.Result;
import com.freshgo.service.StaffService;
import com.freshgo.utils.JwtUtil;
import com.freshgo.vo.StaffLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;

/**
 * 员工管理
 */
@RestController
@RequestMapping({"/admin/staff", "/admin/employee"})
@Slf4j
@Api(tags = "员工相关接口")
@Validated
public class StaffController {

    @Autowired
    private StaffService employeeService;


    /**
     * 登录
     *
     * @param employeeLoginDTO
     * @return
     */
    @PostMapping("/login")
    @ApiOperation(value = "员工登录")
    public Result<StaffLoginVO> login(@RequestBody @Valid StaffLoginDTO employeeLoginDTO) {
        log.info("员工登录，用户名：{}", employeeLoginDTO.getUsername());

        StaffLoginVO employeeLoginVO = employeeService.login(employeeLoginDTO);

        return Result.success(employeeLoginVO);
    }

    /**
     * 退出
     *
     * @return
     */
    @PostMapping("/logout")
    @ApiOperation(value = "员工退出")
    public Result<String> logout() {
        return Result.success();
    }


    /**
     * 新增员工
     * @param employeeDTO
     * @return
     */
    @PostMapping
    @ApiOperation(value = "新增员工")
    @RequireRole(RoleType.ADMIN)
    public Result save(@RequestBody @Valid StaffDTO employeeDTO){
        log.info("新增员工：{}",employeeDTO);
        employeeService.save(employeeDTO);
        return Result.success();
    }

    /**
     * 员工分页查询
     * @param employeePageQueryDTO
     * @return
     */
    @GetMapping("/page")
    @ApiOperation(value = "员工分页查询")
    public Result<PageResult> page(@Valid StaffPageQueryDTO employeePageQueryDTO){
        log.info("员工分页查询：{}",employeePageQueryDTO);
        PageResult pageResult =employeeService.pageQuery(employeePageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 启用禁用员工账号
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation(value = "启用禁用员工账号")
    @RequireRole(RoleType.ADMIN)
    public Result startOrStop(@PathVariable @NotNull(message = "状态不能为空") Integer status, @RequestParam @NotNull(message = "员工ID不能为空") Long id){
        log.info("启用禁用员工账号：{}，{}",status,id);
        employeeService.startOrStop(status,id);
        return Result.success();
    }

    /**
     * 根据id查询员工信息
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation(value = "根据id查询员工信息")
    public Result<Staff> getById(@PathVariable @NotNull(message = "员工ID不能为空") Long id){
        log.info("根据id查询员工信息：{}",id);
        Staff employee = employeeService.getById(id);
        return Result.success(employee);
    }

    /**
     * 编辑员工信息
     * @param employeeDTO
     * @return
     */
    @PutMapping
    @ApiOperation(value = "编辑员工信息")
    @RequireRole(RoleType.ADMIN)
    public Result update(@RequestBody @Valid StaffDTO employeeDTO){
        log.info("编辑员工信息：{}",employeeDTO);
        employeeService.update(employeeDTO);
        return Result.success();
    }

    /**
     * 修改密码
     * @param employeeEditPasswordDTO
     */
    @PutMapping("/editPassword")
    @ApiOperation(value = "修改密码")
    public Result updatePassword(@RequestBody @Valid StaffEditPasswordDTO employeeEditPasswordDTO){
        log.info("员工修改密码，员工ID：{}", employeeEditPasswordDTO.getEmpId());
        employeeService.updatePassword(employeeEditPasswordDTO);
        return Result.success();
    }

}
