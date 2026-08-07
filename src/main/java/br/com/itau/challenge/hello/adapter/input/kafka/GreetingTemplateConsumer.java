package br.com.itau.challenge.hello.adapter.input.kafka;

import br.com.itau.challenge.hello.adapter.input.kafka.dto.GreetingTemplateMessage;
import br.com.itau.challenge.hello.domain.model.GreetingTemplate;
import br.com.itau.challenge.hello.port.input.SaveGreetingTemplateUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class GreetingTemplateConsumer {

	// Consumer responsável por persistir templates de saudação que chegam pelo Kafka.
	// Deve escutar o tópico configurado em application.yaml: ${greeting-templates.topic-name}
	private static final Logger log = LoggerFactory.getLogger(GreetingTemplateConsumer.class);

	private final SaveGreetingTemplateUseCase saveGreetingTemplateUseCase;
	private final ObjectMapper objectMapper;

	public GreetingTemplateConsumer(
			SaveGreetingTemplateUseCase saveGreetingTemplateUseCase,
			ObjectMapper objectMapper) {
		this.saveGreetingTemplateUseCase = saveGreetingTemplateUseCase;
		this.objectMapper = objectMapper;
	}

	@KafkaListener(topics = "${greeting-templates.topic-name}", groupId = "greeting-template-consumer")
	public void consume(String message) {
		// desserializa para GreetingTemplateMessage
		// valida campos obrigatórios (id / template)
		// delega para SaveGreetingTemplateUseCase.saveGreetingTemplate(...)
		try {
			GreetingTemplateMessage msg = objectMapper.readValue(message, GreetingTemplateMessage.class);
			GreetingTemplate template = new GreetingTemplate(msg.id(), msg.template());
			saveGreetingTemplateUseCase.saveGreetingTemplate(template);
		} catch (Exception e) {
			log.error("Erro ao processar template recebido via Kafka: {}", e.getMessage(), e);
			throw new RuntimeException(e); // aciona política de retry / error handler
		}
	}
}
