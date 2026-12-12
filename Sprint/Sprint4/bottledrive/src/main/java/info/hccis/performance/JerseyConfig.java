/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file choose Tools | Templates
 * and open the template in the editor.
 */
package info.hccis.performance;

import info.hccis.performance.rest.TicketOrderService;
import info.hccis.performance.rest.BottleDonationService;
import javax.annotation.PostConstruct;
import javax.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.stereotype.Component;
import io.swagger.v3.jaxrs2.integration.resources.OpenApiResource;
import io.swagger.v3.oas.integration.SwaggerConfiguration;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.Collections;

/**
 *
 * @author Jose Villanueva
 */
@Component
@ApplicationPath("/api")
public class JerseyConfig extends ResourceConfig {

    @PostConstruct
    private void init() {
        registerClasses(TicketOrderService.class, BottleDonationService.class);

        OpenAPI openApi = new OpenAPI()
                .info(new Info().title("Bottle Drive API").version("1.0"))
                .servers(Collections.singletonList(new Server().url("/")));

        SwaggerConfiguration swaggerConfig = new SwaggerConfiguration()
                .openAPI(openApi)
                .resourcePackages(Collections.singleton("info.hccis.performance.rest"));

        register(new OpenApiResource().openApiConfiguration(swaggerConfig));
    }
}