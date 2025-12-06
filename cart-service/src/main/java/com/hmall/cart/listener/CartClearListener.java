package com.hmall.cart.listener;

import com.hmall.api.client.CartClient;
import com.hmall.cart.service.ICartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Collection;
@Slf4j
@Component
@RequiredArgsConstructor
public class CartClearListener {
    private final CartClient cartService;
    @RabbitListener(
            bindings = @QueueBinding(
                    value = @Queue(name = "cart.clear.queue",durable = "true"),
                    exchange = @Exchange(name = "trade.create" , type = ExchangeTypes.TOPIC),
                    key = "cart.clear"
            )
    )
    public void clearCart(Collection<Long> itemIds){
        log.info("清空购物车：{}",itemIds);
        cartService.deleteCartItemByIds(itemIds);
    }
}
