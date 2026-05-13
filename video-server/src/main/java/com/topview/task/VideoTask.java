package com.topview.task;

import com.topview.annotation.Autowired;
import com.topview.annotation.Component;
import com.topview.annotation.Task;
import com.topview.constant.RedisConstant;
import com.topview.entity.Video;
import com.topview.mapper.VideoMapper;
import com.topview.utils.RedisKeyUtil;
import org.redisson.api.RBatch;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@Component
public class VideoTask {

    private static final Logger logger = LoggerFactory.getLogger(VideoTask.class);

    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private VideoMapper videoMapper;

    @Task(interval = 100000)
    public void playCount(){
        RMap<Long, Integer> playMap = redissonClient.getMap(RedisKeyUtil.playCountKey());
        if(playMap == null || playMap.isEmpty()){
            return;
        }

        //收集待同步的播放量数据
        List<Map.Entry<Long, Integer>> entries = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : playMap.entrySet()) {
            if(e.getKey() != null && e.getValue() != null){
                entries.add(e);
            }
        }

        if(entries.isEmpty()){
            return;
        }

        logger.info("开始同步播放量缓存到数据库，共{}条记录", entries.size());

        //批量更新数据库
        int successCount = 0;
        for (Map.Entry<Long, Integer> e : entries) {
            try {
                videoMapper.updatePlayCount(e.getKey(), e.getValue());
                successCount++;
            } catch (Exception ex) {
                logger.error("播放量同步失败: videoId={}, playCount={}", e.getKey(), e.getValue(), ex);
            }
        }

        //先读取详情缓存中受影响的数据
        Set<String> videoIdStrs = new HashSet<>();
        Map<String, Integer> increments = new HashMap<>();
        for (Map.Entry<Long, Integer> e : entries) {
            String idStr = String.valueOf(e.getKey());
            videoIdStrs.add(idStr);
            increments.put(idStr, e.getValue());
        }

        RMap<String, Video> detailMap = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
        Map<String, Video> existingVideos = detailMap.getAll(videoIdStrs);

        //使用RBatch批量执行所有写操作
        RBatch batch = redissonClient.createBatch();
        String hotKey = RedisKeyUtil.videoListKey(RedisConstant.DEFAULT_GROUP_ID, "hot");
        String playCountKey = RedisKeyUtil.playCountKey();

        for (String videoIdStr : videoIdStrs) {
            int increment = increments.get(videoIdStr);

            //更新详情缓存中的 playCount
            if(existingVideos.containsKey(videoIdStr)){
                Video video = existingVideos.get(videoIdStr);
                if(video.getPlayCount() != null){
                    video.setPlayCount(video.getPlayCount() + increment);
                }
                batch.getMap(RedisConstant.VIDEO_DETAIL_HASH).fastPutAsync(videoIdStr, video);
            }

            //精细更新热门排序缓存的分数
            batch.getScoredSortedSet(hotKey).addScoreAsync(videoIdStr, increment);
        }

        //清空播放量计数器
        batch.getMap(playCountKey).deleteAsync();

        try {
            batch.execute();
            logger.info("播放量缓存同步完成: 成功{}/{}条", successCount, entries.size());
        } catch (Exception ex) {
            logger.error("播放量缓存批量更新失败", ex);
        }
    }

}
