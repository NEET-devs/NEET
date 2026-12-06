package net.redtoast.neet.simulation.language;

import net.redtoast.neetapi.values.NeetValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public abstract class LangThread {
    private static Logger logger = LoggerFactory.getLogger("NeetComputers: Threads");
    private int javaLag = 0;
    private boolean killed = false;
    protected String errorMessage = null;
    private UUID uuid;
    public LangThread(){
        uuid = UUID.randomUUID();
    }
    public void log(String message){
        //if (NeetComputersServer.DO_LOGGING) TODO reimplement after config
            logger.info(message);
    }
    public static void error(String message){
        //if (NeetComputersServer.DO_LOGGING) TODO reimplement after config
            logger.warn(message);
    }
    public void kill(String message){
        errorMessage = message;
        killed = true;
    }
    public void kill(){
        killed = true;
    }
    public String getErrorMessage() {
        return errorMessage;
    }
    public UUID getUuid(){
        return uuid;
    }
    public boolean isAlive(){return !killed;}
    public abstract LanguageGeneric getLang();
    public abstract void yield();
    public abstract void tick();
    public abstract String getSource();
    public abstract void insert(String key, NeetValue value);
    public void taxJavaLag(short lagTime){
        javaLag += lagTime;
    }
    public int getJavaTaxBulk(short batch){
        int i = javaLag / batch;
        javaLag %= batch;
        return i;
    }
    public void clearJavaLag(){
        javaLag=0;
    }
}