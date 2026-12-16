package net.redtoast.neet.simulation.apis;

import net.redtoast.neet.simulation.apis.caches.LoaderCache;
import net.redtoast.neet.simulation.apis.caches.PackedFunctionCache;
import net.redtoast.neet.simulation.apis.caches.StaticFunctionCache;
import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.language.NeetThread;
import net.redtoast.neet.simulation.language.NeetLanguage;
import net.redtoast.neetapi.annotations.Neet;
import net.redtoast.neetapi.interfaces.NeetAPI;
import net.redtoast.neetapi.interfaces.Neetable;
import net.redtoast.neetapi.parameterErrors.ParameterException;
import net.redtoast.neetapi.values.NeetException;
import net.redtoast.neetapi.values.NeetFunction;
import net.redtoast.neetapi.values.NeetTable;
import net.redtoast.neetapi.values.NeetValue;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class APIParser {
    private static final Logger profiler = LoggerFactory.getLogger("NeetComputers: Profiler");
    public static final Logger errorLogger = LoggerFactory.getLogger("NeetComputers: Runtime Java Errors");
    private static final Hashtable<Class<? extends Neetable>, LoaderCache> cache = new Hashtable<>();
    private static final LinkedList<APIRegistryEntry> APIs = new LinkedList<>();

    public static class LoaderError extends Throwable {
        public final String message;
        public LoaderError(String message){
            this.message = message;
        }
    }

    public static boolean preemptiveCache(Class<? extends Neetable> clazz){
        if (cache.containsKey(clazz)) return false;
        try{
            Hashtable<String, StaticFunctionCache> functions = new Hashtable<>();
            Hashtable<String, PackedFunctionCache> packedFunctions = new Hashtable<>();
            Method[] buffer = clazz.getMethods();
            for (Method method : buffer){
                if (method.isAnnotationPresent(Neet.class)){
                    NeetParameters ruleset = NeetParameters.deduceParameters(method.getParameters());
                    String funcname = method.getAnnotation(Neet.class).nameOverride().isBlank() ? method.getName() : method.getAnnotation(Neet.class).nameOverride();
                    StaticFunctionCache function = new StaticFunctionCache(method, ruleset , funcname);
                    if (functions.containsKey(funcname)){
                        Set<StaticFunctionCache> set = Set.of(functions.get(funcname), function);
                        packedFunctions.put(funcname, new PackedFunctionCache(funcname, new LinkedList<>(set)));
                        functions.remove(funcname);
                    }else {
                        if (packedFunctions.containsKey(funcname)){
                            packedFunctions.get(funcname).functions.add(function);
                        }else{
                            functions.put(funcname, function);
                        }
                    }
                }
            }
            cache.put(clazz, new LoaderCache(functions.values(), packedFunctions.values()));
        }catch (IllegalArgumentException loaderError){
            throw new RuntimeException(loaderError);
        }
        return true;
    }

    //added a APIRegistery object to the static list of API's to instanciate
    public static void register(APIRegistryEntry registry){
        APIs.add(registry);
    }

    public static void load(Computer computer, NeetThread thread){
        try{
            for (APIRegistryEntry registry : APIs){
                if (registry.predicate(computer)){
                    NeetAPI api = registry.Create(computer);
                    APIFunction[] functions = translateAPI(api, computer);
                    String label = api.getLabel();

                    NeetTable apiTable = new NeetTable();
                    for (APIFunction func : functions){
                        if (func.getName()!=null){
                            apiTable.put(func.getName(), func);
                        } else {
                            throw new LoaderError("Issue encountered loading api '"+label+"': nameless function (try .setName on computer implemented functions)");
                        }
                    }
                    api.postProcessing(apiTable);
                    thread.insert(label, apiTable);
                }
            }
        }catch (LoaderError loaderError){
            throw new RuntimeException(loaderError);
        }
    }

    public static NeetTable TableizeAPI(Neetable exposable, @Nullable Computer computer){
        try{
            APIFunction[] functions = translateAPI(exposable, computer);
            NeetTable apiTable = new NeetTable();
            for (APIFunction func : functions){
                if (func.getName()!=null){
                    apiTable.put(func.getName(), func);
                }else{
                    throw new LoaderError("Issue encountered loading api '"+exposable.getClass().getName()+"': nameless function (try .setName on computer implemented functions)");
                }
            }
            return exposable.postProcessing(apiTable);
        }catch (LoaderError loaderError){
            throw new RuntimeException(loaderError);
        }
    }

    public static void profilerFunction(long startTime, String function, @Nullable Context context){
        short timeSpent = (short) (System.currentTimeMillis() - startTime);
        if (timeSpent>100){
            //if (NeetComputersServer.DO_LOGGING) TODO add configs like goddamn
                profiler.warn(function +" exceeded 100 milliseconds ("+timeSpent+")");
        }
    }

    public record Context(Computer computer, NeetLanguage language){}

    public static APIFunction sandboxFunction(Method method, Object obj, NeetParameters ruleset, Computer computer){
        String funcname = method.isAnnotationPresent(Neet.class) ? method.getAnnotation(Neet.class).nameOverride().isBlank() ? method.getName() : method.getAnnotation(Neet.class).nameOverride() : null;
        APIFunction temp = new APIFunction(ruleset) {
            @Override
            public NeetValue call(NeetValue[] parameters) {
                try {
                    if (computer!=null && obj instanceof Neetable neetable){
                        if (!computer.isOn()) return NeetValue.error("Attempt to call function from killed computer (how did you get here)");
                        neetable.onCall(computer, method);
                    }
                    long timeStarted = System.currentTimeMillis();
                    Context context = computer!=null ? new Context(computer, computer.getLanguage()) : null;
                    Object retun = method.invoke(obj, ruleset.cast(parameters, computer));
                    if (context!=null) profilerFunction(timeStarted, funcname + ruleset, context);
                    return NeetValue.of(retun);
                }catch (InvocationTargetException e){
                    if (e.getTargetException() instanceof NeetException error) {
                        return error;
                    }
//                    if (e.getTargetException() instanceof LuaException error) {TODO cc integration
//                        return Value.asError(error.getMessage());
//                    }
                    if (e.getTargetException() instanceof ParameterException parameterException) {
                        return NeetValue.of(computer==null ? "Language Missing #"+parameterException.getPosition()+":\n"+getParameterRules() : computer.getLanguage().generateError(parameterException)+":\n"+getParameterRules());
                    }
                    printJavaError(e.getTargetException());
                    return NeetValue.error(generateJavaErrorLog(e.getTargetException()));
                }catch (java.lang.Exception e){
                    printJavaError(e);
                    return NeetValue.error(generateJavaErrorLog(e));
                }
            }
        };
        temp.setName(funcname);
        return temp;
    }

    public static APIFunction[] packFunctions(Hashtable<String, LinkedList<APIFunction>> functions, Computer computer){
        APIFunction[] output = new APIFunction[functions.size()];
        AtomicInteger i = new AtomicInteger();
        functions.forEach((key, values) -> {
            if (values.size()==1){
                output[i.get()] = NeetParameters.attachErrors(values.getFirst(), computer);
            }else{
                output[i.get()] = NeetParameters.attachSelectiveErrors(values, key, computer);
            }
            i.getAndIncrement();
        });
        return output;
    }

    public static String generateJavaErrorLog(Throwable error){
        StringBuilder builder = new StringBuilder();
        int interations = 0;
        ArrayList<String> glossary = new ArrayList<>();
        Throwable buffer = error;
        while (buffer!=null) {
            /*write individual error and message*/
            builder.append(interations==0 ? '-' : '>');
            builder.append(':');
            builder.append(buffer.getClass().getName());
            if (buffer.getMessage()!=null){
                builder.append("\n  [ ");
                builder.append(buffer.getMessage());
                builder.append(" ]");
            }

            /*appends stack trace*/
            int stackNumber = 0;
            for (StackTraceElement trace : buffer.getStackTrace()){
                stackNumber++;
                builder.append("\n    ");
                builder.append(stackNumber);
                builder.append(": [");
                builder.append(trace.getLineNumber());
                builder.append("] ");
                builder.append(trace.getClassName());
                builder.append('.');
                builder.append(trace.getMethodName());
                if (trace.getFileName()!=null){
                    builder.append(" [");
                    builder.append(trace.getFileName());
                    if (trace.getLineNumber()>0){
                        builder.append(':');
                        builder.append(trace.getLineNumber());
                    }
                    builder.append(']');
                }
            }
            if (stackNumber==0) builder.append("\n    0: No Valid Stack Trace Available!");
            builder.append('\n');

            /*add class to glossary in reverse order to simplify printing later*/
            glossary.add(0,"  " + (interations + 1) + ':' + buffer.getClass().getName() + '\n');

            /*shift through the error stack*/
            interations++;
            buffer = buffer.getCause();
        }

        /*prepend glossary to string builder*/
        if (glossary.size()>1){
            String title = "Glossary:\n";
            builder.insert(0, new char[]{'\n','\n'}, 0 , 2);
            for (String entry : glossary){
                builder.insert(0, entry.toCharArray(), 0, entry.length());
            }
            builder.insert(0, title.toCharArray(), 0, title.length());
        }

        return "Stack Trace:\n" + builder;
    }

    public static void printJavaError(Throwable error){
        //if (NeetComputersServer.DO_LOGGING) TODO implement config
            errorLogger.warn(generateJavaErrorLog(error), error);
    }

    private static APIFunction packCachedFunction(PackedFunctionCache functionCache, Neetable obj, Computer computer){
        return new APIFunction(NeetParameters.any(), functionCache.name) {
            @Override
            public NeetValue call(NeetValue[] parameters) {
                LinkedList<String> errors = new LinkedList<>();
                LinkedList<String> names = new LinkedList<>();
                for (StaticFunctionCache staticFunction : functionCache.functions){
                    Optional<String> retur = staticFunction.ruleset().canCast(parameters, computer==null ? null : computer.getLanguage());
                    if (!retur.isEmpty()){
                        errors.add(retur.get());
                        names.add(staticFunction.functionName() + staticFunction.ruleset());
                    }else{
                        NeetFunction function = sandboxFunction(staticFunction.method(), obj, staticFunction.ruleset(), computer);
                        return function.invoke(parameters);
                    }
                }
                names.sort(String::compareTo);
                StringBuilder error = new StringBuilder(errors.get(new Random().nextInt(errors.size())));
                for (String string : names){
                    error.append('\n');
                    error.append(string);
                }
                return NeetValue.error(error.toString());
            }
        };
    }

    public static String[] getFunctions(Neetable obj){
        Class<?> _class = obj.getClass();
        LinkedList<String> names = new LinkedList<>();
        Method[] buffer = _class.getMethods();
        for (Method method : buffer) {
            if (method.isAnnotationPresent(Neet.class)) {
                Neet annotation = method.getAnnotation(Neet.class);
                if (annotation.nameOverride().isBlank()){
                    if (!names.contains(method.getName())) names.add(method.getName());
                }else{
                    if (!names.contains(annotation.nameOverride())) names.add(annotation.nameOverride());
                }
            }
        }
        names.sort(String::compareTo);
        return names.toArray(new String[0]);
    }

    public static String getName(Method method){
        if (method.isAnnotationPresent(Neet.class)) {
            Neet annotation = method.getAnnotation(Neet.class);
            if (annotation.nameOverride().isBlank()){
                return method.getName();
            }else{
                return annotation.nameOverride();
            }
        }
        return "helpmeimtrapedinanightmareofmyowncreation";
    }

    public static NeetValue searchAndCall(Neetable obj, Computer computer, String name, NeetValue... args) throws LoaderError {
        Class<?> _class = obj.getClass();
        if (cache.containsKey(_class)) {
            LoaderCache cachedObject = cache.get(_class);
            for (StaticFunctionCache functionCache : cachedObject.functions()){
                if (functionCache.functionName().equals(name)){
                    Optional<String> retur = functionCache.ruleset().canCast(args, computer==null ? null : computer.getLanguage());
                    if (retur.isEmpty()){
                        return sandboxFunction(functionCache.method(), obj, functionCache.ruleset(), computer).invoke(args);
                    }else{
                        return NeetValue.error(retur.get());
                    }
                }
            }
            LinkedList<String> errors = new LinkedList<>();
            LinkedList<String> names = new LinkedList<>();
            for (PackedFunctionCache pFunctionCache : cachedObject.packedFunctions()){
                if (pFunctionCache.name.equals(name)){
                    for (StaticFunctionCache functionCache : pFunctionCache.functions){
                        Optional<String> retur = functionCache.ruleset().canCast(args, cachedObject==null ? null : computer.getLanguage());
                        if (retur.isEmpty()){
                            return sandboxFunction(functionCache.method(), obj, functionCache.ruleset(), computer).invoke(args);
                        }else{
                            errors.add(retur.get());
                            names.add(name + functionCache.ruleset());
                        }
                    }
                }
            }
            if (!errors.isEmpty()){
                names.sort(String::compareTo);
                StringBuilder error = new StringBuilder(errors.get(new Random().nextInt(errors.size())));
                for (String string : names){
                    error.append('\n');
                    error.append(string);
                }
                return NeetValue.error(error.toString());
            }else{
                return NeetValue.error("Cant Find Function '"+name+"'");
            }
        }else{
            Method[] buffer = _class.getMethods();
            LinkedList<String> errors = new LinkedList<>();
            LinkedList<String> names = new LinkedList<>();
            for (Method method : buffer){
                if (getName(method).equals(name)){
                    NeetParameters rules = NeetParameters.deduceParameters(method.getParameters());
                    Optional<String> retur = rules.canCast(args, computer==null ? null : computer.getLanguage());
                    if (retur.isEmpty()){
                        return sandboxFunction(method, obj, rules, computer).invoke(args);
                    }else{
                        errors.add(retur.get());
                        names.add(name + rules);
                    }
                }
            }
            if (errors.isEmpty()){
                return NeetValue.error("Cant Find Function '"+name+"'");
            }else if (errors.size()==1){
                return NeetValue.error(errors.getFirst());
            }else{
                names.sort(String::compareTo);
                StringBuilder error = new StringBuilder(errors.get(new Random().nextInt(errors.size())));
                for (String string : names){
                    error.append('\n');
                    error.append(string);
                }
                return NeetValue.error(error.toString());
            }
        }
    }

    public static APIFunction[] translateAPI(Neetable obj, @Nullable Computer computer) throws LoaderError {
        if (!cache.containsKey(obj.getClass())) {
            Class<?> _class = obj.getClass();
            Hashtable<String, LinkedList<APIFunction>> functions = new Hashtable<>();
            Method[] buffer = _class.getMethods();
            for (Method method : buffer) {
                if (method.isAnnotationPresent(Neet.class)) {
                    NeetParameters ruleset = NeetParameters.deduceParameters(method.getParameters());
                    APIFunction function = sandboxFunction(method, obj, ruleset, computer);
                    if (functions.containsKey(function.getName())) {
                        functions.get(function.getName()).add(function);
                    } else {
                        functions.put(function.getName(), new LinkedList<>(Set.of(function)));
                    }
                }
            }
            return packFunctions(functions, computer);
        }else{
            LoaderCache cachedLoader = cache.get(obj.getClass());
            LinkedList<APIFunction> functions = new LinkedList<>();
            for (StaticFunctionCache staticFunctionCache : cachedLoader.functions()){
                functions.add(sandboxFunction(staticFunctionCache.method(), obj, staticFunctionCache.ruleset(), computer));
            }
            for (PackedFunctionCache packedFunctionCache : cachedLoader.packedFunctions()){
                functions.add(packCachedFunction(packedFunctionCache, obj, computer));
            }
            functions.sort(Comparator.comparing(APIFunction::getName));
            return functions.toArray(new APIFunction[]{});
        }
    }
}
