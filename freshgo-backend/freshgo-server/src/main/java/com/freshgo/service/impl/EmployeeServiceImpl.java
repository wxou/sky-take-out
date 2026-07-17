package com.freshgo.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.freshgo.constant.JwtClaimsConstant;
import com.freshgo.constant.MessageConstant;
import com.freshgo.constant.PasswordConstant;
import com.freshgo.constant.StatusConstant;
import com.freshgo.context.BaseContext;
import com.freshgo.dto.EmployeeDTO;
import com.freshgo.dto.EmployeeEditPasswordDTO;
import com.freshgo.dto.EmployeeLoginDTO;
import com.freshgo.dto.EmployeePageQueryDTO;
import com.freshgo.entity.Employee;
import com.freshgo.exception.AccountLockedException;
import com.freshgo.exception.AccountNotFoundException;
import com.freshgo.exception.PasswordErrorException;
import com.freshgo.mapper.EmployeeMapper;
import com.freshgo.properties.JwtProperties;
import com.freshgo.result.PageResult;
import com.freshgo.service.EmployeeService;
import com.freshgo.utils.JwtUtil;
import com.freshgo.vo.EmployeeLoginVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.RequestBody;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private JwtProperties jwtProperties;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    public EmployeeLoginVO login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        // BCrypt 为当前格式；旧的 MD5 仅用于兼容迁移。
        if (!matchesPassword(password, employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        if (isLegacyMd5(employee.getPassword())) {
            employeeMapper.updatePasswordHash(employee.getId(), passwordEncoder.encode(password), LocalDateTime.now());
        }

        //登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);

        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .token(token)
                .build();

        //3、返回前端要求的vo对象
        return employeeLoginVO;
    }


    /**
     * 新增员工
     * @param employeeDTO
     */
    @Override
    public void save(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();

        //对象属性拷贝
        BeanUtils.copyProperties(employeeDTO, employee);

        //设置账号状态,默认正常状态(1表示正常,0表示锁定)
        employee.setStatus(StatusConstant.ENABLE);

        //设置默认密码,123456
        employee.setPassword(passwordEncoder.encode(PasswordConstant.DEFAULT_PASSWORD));

        //设置当前记录的创建时间和修改时间
//        employee.setCreateTime(LocalDateTime.now());
//        employee.setUpdateTime(LocalDateTime.now());

        //设置创建人ID和修改人ID
//        employee.setCreateUser(BaseContext.getCurrentId());
//        employee.setUpdateUser(BaseContext.getCurrentId());

        employeeMapper.insert(employee);

    }

    /**
     * 员工分页查询
     * @param employeePageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO) {
        //开始分页查询
        PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize());

        Page<Employee> page = employeeMapper.pageQuery(employeePageQueryDTO);

        long total = page.getTotal();
        List<Employee> records = page.getResult();

        return new PageResult(total, records);
    }

    /**
     * 启用禁用员工账号
     * @param status
     * @param id
     */
    @Override
    public void startOrStop(Integer status, Long id) {

        Employee employee = Employee.builder()
                .status(status)
                .id(id)
                .build();

        employeeMapper.update(employee);
    }

    /**
     * 根据id查询员工信息
     * @param id
     * @return
     */
    @Override
    public Employee getById(Long id) {
        Employee employee =employeeMapper.getById(id);
        employee.setPassword("****");
        return  employee;
    }

    /**
     * 编辑员工信息
     * @param employeeDTO
     */
    @Override
    public void update(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);

        employeeMapper.update(employee);
    }


    /**
     * 修改密码
     * @param employeeEditPasswordDTO
     */
    @Override
    public void updatePassword(@RequestBody EmployeeEditPasswordDTO employeeEditPasswordDTO) {
        employeeEditPasswordDTO.setEmpId(BaseContext.getCurrentId());
        //旧密码查询是否正确
        Employee employee = employeeMapper.getById(employeeEditPasswordDTO.getEmpId());
        if (employee == null || !matchesPassword(employeeEditPasswordDTO.getOldPassword(), employee.getPassword())){
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }
        employeeEditPasswordDTO.setNewPassword(passwordEncoder.encode(employeeEditPasswordDTO.getNewPassword()));

        employeeEditPasswordDTO.setUpdateTime(LocalDateTime.now());
        employeeEditPasswordDTO.setUpdateUser(BaseContext.getCurrentId());

        employeeMapper.updatePassword(employeeEditPasswordDTO);
    }

    private boolean matchesPassword(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }
        if (storedPassword.startsWith("$2a$")
                || storedPassword.startsWith("$2b$")
                || storedPassword.startsWith("$2y$")) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }
        if (isLegacyMd5(storedPassword)) {
            String digest = DigestUtils.md5DigestAsHex(rawPassword.getBytes(StandardCharsets.UTF_8));
            return digest.equalsIgnoreCase(storedPassword);
        }
        return false;
    }

    private boolean isLegacyMd5(String password) {
        return password != null && password.matches("(?i)^[0-9a-f]{32}$");
    }

}
