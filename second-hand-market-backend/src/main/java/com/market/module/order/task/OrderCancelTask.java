package com.market.module.order.task;

import com.market.module.order.service.OrderCancelService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 订单自动取消任务
 * 
 * 监听 Redisson 延迟队列，处理超时未支付的订单
 */
@Slf4j
@Component
public class OrderCancelTask {

    private final OrderCancelService orderCancelService;
    private final RedissonClient redissonClient;
    private final ExecutorService executorService;
    private volatile boolean running = false;

    private static final String DELAY_QUEUE_NAME = "order:cancel:delay:queue";

    public OrderCancelTask(OrderCancelService orderCancelService, RedissonClient redissonClient) {
        this.orderCancelService = orderCancelService;
        this.redissonClient = redissonClient;
        this.executorService = Executors.newSingleThreadExecutor(r -> {
            Thread thread = new Thread(r, "order-cancel-task");
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * 启动监听任务
     */
    @PostConstruct
    public void start() {
        running = true;
        executorService.submit(this::listenDelayQueue);
        log.info("订单自动取消任务已启动");
    }

    /**
     * 停止监听任务
     */
    @PreDestroy
    public void stop() {
        running = false;
        executorService.shutdown();
        log.info("订单自动取消任务已停止");
    }

    /**
     * 监听延迟队列
     */
    private void listenDelayQueue() {
        RBlockingQueue<String> blockingQueue = redissonClient.getBlockingQueue(DELAY_QUEUE_NAME);

        while (running) {
            try {
                // 阻塞等待队列中的元素
                String orderNo = blockingQueue.take();
                
                log.info("从延迟队列中取出订单: orderNo={}", orderNo);

                // 处理超时订单
                try {
                    orderCancelService.cancelUnpaidOrder(orderNo);
                } catch (Exception e) {
                    log.error("处理超时订单失败: orderNo={}", orderNo, e);
                }

            } catch (InterruptedException e) {
                log.warn("延迟队列监听被中断", e);
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.error("延迟队列监听异常", e);
                // 发生异常后继续监听
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        log.info("延迟队列监听已退出");
    }
}
