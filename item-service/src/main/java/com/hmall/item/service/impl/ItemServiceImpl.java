package com.hmall.item.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmall.api.dto.ItemDTO;
import com.hmall.api.dto.OrderDetailDTO;
import com.hmall.common.exception.BizIllegalException;
import com.hmall.common.utils.BeanUtils;
import com.hmall.item.domain.po.Item;
import com.hmall.item.mapper.ItemMapper;
import com.hmall.item.service.IItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

/**
 * <p>
 * 商品表 服务实现类
 * </p>
 *
 * @author 虎哥
 */
@Service
public class ItemServiceImpl extends ServiceImpl<ItemMapper, Item> implements IItemService {

    @Override
    @Transactional
    public void deductStock(List<OrderDetailDTO> items) {
        // 定义要执行的SQL语句标识符，对应mapper中的updateStock方法
        String sqlStatement = "com.hmall.item.mapper.ItemMapper.updateStock";
        boolean success = false;
        try {
            // 批量执行库存扣减操作，对每个订单项调用一次SQL更新
            success = executeBatch(items, (sqlSession, entity) -> sqlSession.update(sqlStatement, entity));
        } catch (Exception e) {
            // 捕获执行过程中的异常，如SQL执行错误等，并抛出业务异常
            throw new BizIllegalException("更新库存异常，可能是库存不足!", e);
        }
        // 如果批量执行没有完全成功，则说明库存不足，抛出相应异常
        if (!success) {
            throw new BizIllegalException("库存不足！");
        }
    }

    /*
        查询商品
     */
    @Override
    public List<ItemDTO> queryItemByIds(Collection<Long> ids) {
        return BeanUtils.copyList(listByIds(ids), ItemDTO.class);
    }
}
