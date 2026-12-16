package net.redtoast.neet.registry;

import net.redtoast.neet.simulation.apis.APIFunction;
import net.redtoast.neet.simulation.apis.APIParser;
import net.redtoast.neet.simulation.apis.APIRegistryEntry;
import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.language.NeetThread;
import net.redtoast.neetapi.interfaces.NeetAPI;
import net.redtoast.neetapi.values.NeetTable;
import org.jetbrains.annotations.ApiStatus;

import java.util.LinkedList;
import java.util.function.Function;

public class APIRegistry {
    private static final LinkedList<Function<Computer, NeetAPI>> APIs = new LinkedList<>();

    public static void register(Function<Computer, NeetAPI> APIConstructor) {APIs.add(APIConstructor);}

    @ApiStatus.Internal
    public static void load(Computer computer){
        try{
            for (Function<Computer, NeetAPI> registry : APIs){
                NeetAPI api = registry.apply(computer);
                if (api!=null) {
                    APIFunction[] functions = APIParser.translateAPI(api, computer);
                    String label = api.getLabel();

                    NeetTable apiTable = new NeetTable();
                    for (APIFunction func : functions){
                        if (func.getName()!=null){
                            apiTable.put(func.getName(), func);
                        } else {
                            throw new APIParser.LoaderError("Issue encountered loading api '"+label+"': nameless function (try .setName on computer implemented functions)");
                        }
                    }
                    api.postProcessing(apiTable);
                    computer.getThread().insert(label, apiTable);
                }
            }
        }catch (APIParser.LoaderError loaderError){
            throw new RuntimeException(loaderError);
        }
    }
}
