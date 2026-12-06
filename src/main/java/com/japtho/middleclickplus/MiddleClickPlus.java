package com.japtho.middleclickplus;

import com.japtho.middleclickplus.modules.MiddleClickPlusModule;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;

public class MiddleClickPlus extends MeteorAddon {
    public static final Category CATEGORY = new Category("Meteor Macro");

    @Override
    public void onInitialize() {
        Modules.get().add(new MiddleClickPlusModule());
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "com.japtho.middleclickplus";
    }

    @Override
    public GithubRepo getRepo() {
        return new GithubRepo("Japtho", "meteor-middleclick-");
    }
}
