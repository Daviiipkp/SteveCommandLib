package com.daviipkp.SteveCommandLib.instance;


import com.daviipkp.SteveCommandLib.SteveCommandLib;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class Command {

    protected boolean finished = false;
    protected boolean running = false;

    public boolean isFinished() {
        return finished;
    }

    public void finish() {
        this.finished = true;
        this.running = false;
        SteveCommandLib.systemPrint("Finished " + this.getClass().getSimpleName());
    }

    public abstract void handleError(Exception e);

    public String getID() {
        return this.getClass().getSimpleName();
    };

    public boolean isRunning() {return running;}

    public void execute(long delta) {
    };

    public void start() {
        if(!finished) {
            running = true;
        }else{
            SteveCommandLib.systemPrint("Tried to start " + getID() + " but it's already finished.");
            return;
        }
        SteveCommandLib.systemPrint("Started " + getID());
    }

    public void stop() {
        running = false;
        SteveCommandLib.systemPrint("Stopped " + getID());
    }


}
