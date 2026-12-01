package qa.guru.config;

import org.aeonbits.owner.Config;

@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "system:env",
        "classpath:config.properties"
})
public interface SelenoidTestConfig extends Config {
    @Key("SELENOID_USER")
    @DefaultValue("user")
    String selenoidUser();

    @Key("SELENOID_PASS")
    @DefaultValue("pass")
    String selenoidPass();
}
