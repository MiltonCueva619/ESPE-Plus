package com.espe_plus;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
@AiService
public interface ESPEPlusAIService {
    @UserMessage("""
            Genera un saludo de bienvenida a la plataforma de Gestion de Peliculas ESPEPlus
            Usa menos de 120 caracteres
            """)
    String generateGreeting();
}
