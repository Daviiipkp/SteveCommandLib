package com.daviipkp.SteveCommandLib;

import com.daviipkp.SteveCommandLib.instance.*;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SteveCommandLib {

    private static final List<QueuedCommand> queuedCommands = new CopyOnWriteArrayList<>();
    private static final List<TriggeredCommand> triggeredCommands = new CopyOnWriteArrayList<>();
    private static final ExecutorService pool = Executors.newFixedThreadPool(6);

    private static final CommandBuilder commandBuilder = new CommandBuilder();

    private static long threadTPS = 50;

    private static long DELTA = 0;

    private static boolean debug = false;
    public static void debug(boolean debug) {
        SteveCommandLib.debug = debug;
    }

    public static void addCommand(Command arg0) {
        if(arg0 instanceof QueuedCommand) {
            queuedCommands.add(((QueuedCommand)arg0));
            systemPrint("Added queued command " + arg0.getClass().getSimpleName() + " to list!");
        }else if(arg0 instanceof ParallelCommand) {
            arg0.start();
            systemPrint("Added parallel command " + arg0.getClass().getSimpleName() + " to thread pool!");
        }else if(arg0 instanceof TriggeredCommand) {
            arg0.start();
            triggeredCommands.add(((TriggeredCommand)arg0));
            systemPrint("Added triggered command " + arg0.getClass().getSimpleName() + " to list!");
        }
    }

    public static void tick(long tickDelta) {
        DELTA += tickDelta;
        if(!queuedCommands.isEmpty()) {
            QueuedCommand q = queuedCommands.get(0);
            if(!q.isFinished()){
                if(!q.isRunning()){
                    q.start();
                }
                q.execute(tickDelta);
                if(q.isFinished()) {
                   queuedCommands.remove(0);
                }
            }else{
                queuedCommands.remove(0);
            }
        }

        if(!triggeredCommands.isEmpty()) {
            triggeredCommands.stream().forEach((command) -> {
               command.tick(tickDelta);
               if(command.isFinished())triggeredCommands.remove(command);
            });
        }
    }

    public static CommandBuilder getCommandBuilder() {
        return commandBuilder;
    }


    public static void systemPrint(String s) {
        if(debug) {
            System.out.println("[Command System] " + s);
        }
    }

    public static void addToParallelPool(ParallelCommand arg0) {
        pool.submit(() -> {
            try {
                while(arg0.isRunning()) {
                    if(DELTA >= 1000/threadTPS) {
                        arg0.execute(DELTA);
                        DELTA = 0;
                    }
                }
            } catch (Exception e) {
                arg0.finish();
            }
        });
    }

    public static long getThreadTPS() {
        return threadTPS;
    }

    public static void setThreadTPS(long threadTPS) {
        SteveCommandLib.threadTPS = threadTPS;
    }
}
