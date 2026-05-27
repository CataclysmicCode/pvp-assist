package com.cataclysmiccode.pvpassist.module;

import com.cataclysmiccode.pvpassist.module.impl.AutoTotemModule;
import com.cataclysmiccode.pvpassist.module.impl.AnchorModule;
import com.cataclysmiccode.pvpassist.module.impl.ClickDelayModule;
import com.cataclysmiccode.pvpassist.module.impl.ChatSpammerModule;
import com.cataclysmiccode.pvpassist.module.impl.TpaHereModule;
import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // Register your modules here
        add(new AutoTotemModule());
        add(new ClickDelayModule());
        add(new ChatSpammerModule());
        add(new TpaHereModule());
        // add(new AnchorModule());
        // add(new MaceAimModule());
    }

    private void add(Module m) {
        modules.add(m);
    }

    public List<Module> getModules() {
        return modules;
    }

    public Module getModuleByName(String name) {
        return modules.stream()
                .filter(m -> m.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
}