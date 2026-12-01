package qa.guru.config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.aeonbits.owner.ConfigFactory;

import static io.restassured.RestAssured.preemptive;

public class SpecFactory {
    // Один экземпляр конфига на всё приложение — Owner кеширует сам
    public static final SelenoidTestConfig CFG = ConfigFactory.create(
            SelenoidTestConfig.class, System.getProperties());

    public static RequestSpecification getSpec(String baseUrl, AuthType authType) {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON);

        if (authType == AuthType.BASIC) {
            // Если сервису нужен Basic Auth
            builder.setAuth(preemptive().basic(CFG.selenoidUser(), CFG.selenoidPass()));
        }
        // Если появится BEARER, просто добавим else if...

        return builder.build();
    }
}
