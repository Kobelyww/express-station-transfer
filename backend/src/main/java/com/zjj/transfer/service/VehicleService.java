package com.zjj.transfer.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zjj.transfer.common.BusinessException;
import com.zjj.transfer.entity.Vehicle;
import com.zjj.transfer.mapper.VehicleMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class VehicleService {
    private final VehicleMapper vehicleMapper;

    public VehicleService(VehicleMapper vehicleMapper) {
        this.vehicleMapper = vehicleMapper;
    }

    public List<Vehicle> list(String status) {
        LambdaQueryWrapper<Vehicle> q = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) q.eq(Vehicle::getStatus, status);
        return vehicleMapper.selectList(q);
    }

    public Vehicle save(Vehicle vehicle) {
        if (vehicle.getId() == null) {
            vehicleMapper.insert(vehicle);
        } else {
            vehicleMapper.updateById(vehicle);
        }
        return vehicle;
    }

    public Vehicle getById(Long id) {
        Vehicle v = vehicleMapper.selectById(id);
        if (v == null) throw new BusinessException("车辆不存在");
        return v;
    }
}
