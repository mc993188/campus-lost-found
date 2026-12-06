package org.example.springboottext.lostfound.task;

import lombok.extern.slf4j.Slf4j;
import org.example.springboottext.lostfound.mapper.ClaimRecordMapper;
import org.example.springboottext.lostfound.mapper.FoundItemMapper;
import org.example.springboottext.lostfound.mapper.LostItemMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// 定时器：每分钟在控制台打一次统计数据，答辩演示用
@Slf4j
@Component
@ConditionalOnProperty(name = "app.stat-task.enabled", havingValue = "true", matchIfMissing = true)
public class StatTask {
    private final LostItemMapper lostMapper;
    private final FoundItemMapper foundMapper;
    private final ClaimRecordMapper claimMapper;

    public StatTask(LostItemMapper lostMapper, FoundItemMapper foundMapper, ClaimRecordMapper claimMapper) {
        this.lostMapper = lostMapper;
        this.foundMapper = foundMapper;
        this.claimMapper = claimMapper;
    }

    @Scheduled(fixedDelay = 60000, initialDelay = 30000)
    public void report() {
        long lost = lostMapper.selectByQuery(new org.example.springboottext.lostfound.entity.ItemQuery()).size();
        long found = foundMapper.selectByQuery(new org.example.springboottext.lostfound.entity.ItemQuery()).size();
        long pending = claimMapper.selectByQuery(new org.example.springboottext.lostfound.entity.ClaimQuery()).size();
        log.info("[定时统计] 失物 {}, 招领 {}, 认领记录 {}", lost, found, pending);
    }
}
