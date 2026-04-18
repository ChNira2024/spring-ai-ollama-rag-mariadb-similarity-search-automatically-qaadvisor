package springai.ollama.rag.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class RagServiceImpl implements IRagService{
	private static final Logger logger = LoggerFactory.getLogger(RagServiceImpl.class);

    private final ChatClient chatClient;
    private VectorStore vectorStore;

    public RagServiceImpl(ChatClient chatClient,VectorStore vectorStore) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
    }

  //Use @Value to inject file
   // @Value("classpath:prompts/system-message.st")
    //private Resource systemMessageResource;
    
    @Value("classpath:prompts/user-message.st")
    private Resource userMessage;
    
    
	  // Ask question (RAG)
    @Override
    public String askQuestion(String question) {

    	//load data from vector database using QuestionAnswerAdvisor

    	// pass in context
    	return this.chatClient
    	.prompt () 
    	.advisors(QuestionAnswerAdvisor.builder(vectorStore).searchRequest(SearchRequest.builder().topK(3).similarityThreshold(0.5).build()).build())
    	.user(user->user.text(this.userMessage).param("query", question))
    	.call() 
    	.content();
    	}

}