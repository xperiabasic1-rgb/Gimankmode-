package com.crotcon.iconpack.applications;

import androidx.annotation.NonNull;
import com.crotcon.iconpack.R;
import candybar.lib.applications.CandyBarApplication;

public class CrotconApplication extends CandyBarApplication {
    @NonNull
    @Override
    public Class<?> getDrawableClass() {
        return R.drawable.class;
    }

    @NonNull
    @Override
    public Configuration onInit() {
        Configuration config = new Configuration();
        config.setGenerateAppFilter(true);
        config.setGenerateAppMap(true);
        config.setGenerateThemeResources(true);
        return config;
    }
}
