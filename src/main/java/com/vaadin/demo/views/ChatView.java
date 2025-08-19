package com.vaadin.demo.views;

import com.vaadin.demo.AiAssistant;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.messages.MessageListItem;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.util.UUID;

@PageTitle("Chat")
@Route(value = "", layout = MainLayout.class)
public class ChatView extends VerticalLayout {

    private final AiAssistant aiAssistant;

    private final MessageList messageList = new MessageList();
    private final MessageInput messageInput = new MessageInput();
    private final Scroller scroller = new Scroller(messageList);

    private String chatId = UUID.randomUUID().toString();

    public ChatView(AiAssistant aiAssistant) {
        this.aiAssistant = aiAssistant;

        var newChatButton = new Button("New Chat");
        newChatButton.addClassName("new-chat-button");
        newChatButton.addClickListener(e -> {
            chatId = UUID.randomUUID().toString();
            messageList.getItems().clear();
            messageInput.focus();
        });
        add(newChatButton);

        messageList.addClassNames(LumoUtility.MaxWidth.SCREEN_MEDIUM);
        messageList.setMarkdown(true);

        scroller.addClassNames(LumoUtility.AlignContent.END, LumoUtility.MaxWidth.SCREEN_MEDIUM);
        scroller.setWidthFull();
        addAndExpand(scroller);

        messageInput.addClassNames(LumoUtility.MaxWidth.SCREEN_MEDIUM);
        messageInput.setWidthFull();
        messageInput.addSubmitListener(this::onSubmit);
        messageInput.focus();
        add(messageInput);

        setAlignItems(Alignment.CENTER);
        setPadding(false);
        setSpacing(false);
    }

    private void onSubmit(MessageInput.SubmitEvent submitEvent) {

            var uiOptional = submitEvent.getSource().getUI();

            var questionText = submitEvent.getValue();
            var question = new MessageListItem(questionText, "You");
            question.setUserColorIndex(1);
            question.addClassNames("you");

            var answer = new MessageListItem("...", "Assistant");
            answer.setUserColorIndex(0);

            messageList.addItem(question);
            messageList.addItem(answer);

            aiAssistant.chat(chatId, questionText)
                    .onPartialResponse(answerToken ->
                        uiOptional.ifPresent(ui ->
                            ui.access(() -> {
                                if (answer.getText().equals("..."))
                                    answer.setText("");
                                answer.appendText(answerToken);
                                scroller.scrollToBottom();
                            })
                        )
                    )
                    .onError(err -> System.err.println("ooops" + err.toString()))
                    .start();

    }
}
