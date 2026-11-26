package tn.sesame.driveeasy.gateway;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Filtre personnalisé global : attribue un identifiant X-Request-Id à chaque requête
 * (transmis aux services et renvoyé au client) et journalise méthode, chemin, statut et durée.
 */
@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long debut = System.currentTimeMillis();
        String requestId = UUID.randomUUID().toString();
        String methode = exchange.getRequest().getMethod().name();
        String chemin = exchange.getRequest().getURI().getPath();

        ServerHttpRequest requete = exchange.getRequest().mutate().header("X-Request-Id", requestId).build();
        exchange.getResponse().getHeaders().add("X-Request-Id", requestId);
        log.info("--> {} {} [{}]", methode, chemin, requestId);

        return chain.filter(exchange.mutate().request(requete).build())
                .doFinally(signal -> log.info("<-- {} {} : {} ({} ms)", methode, chemin,
                        exchange.getResponse().getStatusCode(), System.currentTimeMillis() - debut));
    }

    @Override
    public int getOrder() {
        return -1;   // exécuté en premier
    }
}
