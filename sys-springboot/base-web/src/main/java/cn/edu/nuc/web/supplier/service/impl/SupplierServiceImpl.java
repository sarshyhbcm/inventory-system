package cn.edu.nuc.web.supplier.service.impl;

import cn.edu.nuc.web.supplier.entity.Supplier;
import cn.edu.nuc.web.supplier.mapper.SupplierMapper;
import cn.edu.nuc.web.supplier.service.SupplierService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements SupplierService {
}