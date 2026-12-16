package net.redtoast.neetapi.interfaces;

import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neetapi.values.NeetTable;

import java.lang.reflect.Method;

public interface Neetable {
    default void onCall(Computer computer, Method method){}
    default NeetTable postProcessing(NeetTable self){
        return self;
    }
}
