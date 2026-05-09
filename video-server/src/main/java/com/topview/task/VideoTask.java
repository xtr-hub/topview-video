package com.topview.task;

import com.topview.annotation.Component;
import com.topview.annotation.Task;

@Component
public class VideoTask {



    @Task(interval = 1000)
    public void playCount(){

    }

}
