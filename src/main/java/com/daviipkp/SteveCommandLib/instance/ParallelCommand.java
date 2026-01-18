package com.daviipkp.SteveCommandLib.instance;

import com.daviipkp.SteveCommandLib.SteveCommandLib;

public abstract class ParallelCommand extends Command {

    @Override
    public void start() {
        super.start();
        SteveCommandLib.addToParallelPool(this);
    }

    @Override
    public void stop() {
        super.stop();
        Thread.currentThread().interrupt();
    }
}
