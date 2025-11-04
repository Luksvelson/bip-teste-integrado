package com.example.backend.config;

import com.example.ejb.service.BeneficioEjbServiceRemote;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Properties;

/**
 * Configuração para lookup remoto do EJB.
 *
 * Esta classe cria um bean do Spring que faz lookup do EJB
 * rodando em um servidor Jakarta EE (WildFly/TomEE) via JNDI.
 */
@Configuration
@Slf4j
public class EjbConfig {

    @Value("${ejb.remote.host:localhost}")
    private String ejbHost;

    @Value("${ejb.remote.port:8080}")
    private int ejbPort;

    @Value("${ejb.remote.username:}")
    private String ejbUsername;

    @Value("${ejb.remote.password:}")
    private String ejbPassword;

    /**
     * Cria bean do EJB via JNDI lookup.
     *
     * JNDI Name Pattern para WildFly:
     * ejb:/{app-name}/{module-name}/{distinct-name}/{bean-name}!{interface-name}
     *
     * Exemplo:
     * ejb:/ejb-module/BeneficioEjbService!com.example.ejb.service.BeneficioEjbServiceRemote
     */
    @Bean
    public BeneficioEjbServiceRemote beneficioEjbService() throws NamingException {
        log.info("Iniciando lookup remoto do EJB...");
        log.info("Host: {}, Port: {}", ejbHost, ejbPort);

        try {
            Properties props = new Properties();

            // Configuração para WildFly

            props.put(Context.INITIAL_CONTEXT_FACTORY,
                    "org.wildfly.naming.client.WildFlyInitialContextFactory");
            props.put(Context.PROVIDER_URL,
                    String.format("remote+http://%s:%d", ejbHost, ejbPort));

            // Autenticação (se necessário)
            if (ejbUsername != null && !ejbUsername.isEmpty()) {
                props.put(Context.SECURITY_PRINCIPAL, ejbUsername);
                props.put(Context.SECURITY_CREDENTIALS, ejbPassword);
            }

            props.put("remote.connection.default.connect.options.org.xnio.Options.SASL_POLICY_NOANONYMOUS", "false");

            // Configurações adicionais do WildFly
            props.put("jboss.naming.client.ejb.context", true);

            Context context = new InitialContext(props);

            // JNDI Name do EJB
            // Formato: ejb:/{app-name}/{module-name}/{bean-name}!{interface}
            String jndiName = "ejb:/ejb-module/BeneficioEjbService!" +
                    "com.example.ejb.service.BeneficioEjbServiceRemote";

            log.info("Fazendo lookup de: {}", jndiName);

            BeneficioEjbServiceRemote ejbService =
                    (BeneficioEjbServiceRemote) context.lookup(jndiName);

            log.info("EJB lookup realizado com sucesso!");

            return ejbService;

        } catch (NamingException e) {
            log.error("Erro ao fazer lookup do EJB: {}", e.getMessage());
            log.error("Certifique-se de que:");
            log.error("1. WildFly/TomEE está rodando");
            log.error("2. O módulo EJB está deployado");
            log.error("3. O host e porta estão corretos");
            throw e;
        }
    }

    /**
     * Método alternativo para TomEE (caso use TomEE ao invés de WildFly).
     */
    // @Bean
    public BeneficioEjbServiceRemote beneficioEjbServiceTomEE() throws NamingException {
        Properties props = new Properties();

        // Configuração para TomEE
        props.put(Context.INITIAL_CONTEXT_FACTORY,
                "org.apache.openejb.client.RemoteInitialContextFactory");
        props.put(Context.PROVIDER_URL,
                String.format("http://%s:%d/tomee/ejb", ejbHost, ejbPort));

        Context context = new InitialContext(props);

        // JNDI Name para TomEE
        String jndiName = "ejb/BeneficioEjbServiceRemote";

        return (BeneficioEjbServiceRemote) context.lookup(jndiName);
    }
}