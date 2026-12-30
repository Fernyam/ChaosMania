package net.fernyam.chaosmania.data.settings.base;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fernyam.chaosmania.ChaosManiaMod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.locks.ReentrantReadWriteLock;

public class BaseSettingManager
{
    protected static final Logger LOGGER = LogManager.getLogger(ChaosManiaMod.MOD_ID);
    protected static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
}
