package com.fooddelivery.order_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.saaj.SaajSoapMessageFactory;
import org.springframework.ws.transport.http.HttpUrlConnectionMessageSender;

import java.time.Duration;

@Configuration
public class SoapConfig {

    @Bean
    public WebServiceTemplate posWebServiceTemplate(@Value("${order.soap.url}") String url,
                                                    @Value("${order.soap.timeout-ms}") long timeoutMs) throws Exception {
        SaajSoapMessageFactory messageFactory = new SaajSoapMessageFactory();
        messageFactory.afterPropertiesSet();

        HttpUrlConnectionMessageSender sender = new HttpUrlConnectionMessageSender();
        sender.setConnectionTimeout(Duration.ofMillis(timeoutMs));
        sender.setReadTimeout(Duration.ofMillis(timeoutMs));

        WebServiceTemplate template = new WebServiceTemplate(messageFactory);
        template.setDefaultUri(url);
        template.setMessageSender(sender);
        return template;
    }
}