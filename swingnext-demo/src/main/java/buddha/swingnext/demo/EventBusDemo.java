package buddha.swingnext.demo;

import buddha.swingnext.component.JEventPanel;
import buddha.swingnext.SwingNext;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * 两个 JEventPanel 通过 EventBus 通信的示例。
 */
public final class EventBusDemo {

    private EventBusDemo() {
    }

    public record MessageEvent(String text) {
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(EventBusDemo::show);
    }

    private static void show() {
        JLabel received = SwingNext.label("等待消息…").muted().build();
        JTextField input = SwingNext.textField()
                .placeholder("输入消息后发送")
                .build();

        JEventPanel receiver = SwingNext.panel("fill, insets 16", "[grow,fill]", "[]8[]")
                .add(SwingNext.label("接收面板").subtitle(), "growx, wrap")
                .add(received, "growx")
                .build();
        receiver.on(MessageEvent.class, event ->
                received.setText("收到：" + event.text()));

        JEventPanel sender = SwingNext.panel("fill, insets 16", "[grow,fill]", "[]8[]")
                .add(SwingNext.label("发送面板").subtitle(), "growx, wrap")
                .add(input, "growx, wrap")
                .build();

        JButton send = SwingNext.button("发送").primary().build();
        send.addActionListener(event -> {
            String text = input.getText().strip();
            if (!text.isEmpty()) {
                sender.post(new MessageEvent(text));
                input.setText("");
            }
        });
        sender.add(send, "right");

        JPanel content = SwingNext.hBox(16)
                .add(sender, "grow, push")
                .add(receiver, "grow, push")
                .build();

        SwingNext.frame("EventBus · JEventPanel")
                .size(760, 340)
                .center()
                .content(content)
                .show();
    }
}
