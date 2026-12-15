package buddha.swinglet.demo;

import buddha.swinglet.component.JEventPanel;
import buddha.swinglet.Swinglet;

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
        Swinglet.install();
        Swinglet.onEdt(EventBusDemo::show);
    }

    private static void show() {
        JLabel received = Swinglet.label("等待消息…").muted().build();
        JTextField input = Swinglet.textField()
                .placeholder("输入消息后发送")
                .build();

        JEventPanel receiver = Swinglet.panel("fill, insets 16", "[grow,fill]", "[]8[]")
                .add(Swinglet.label("接收面板").subtitle(), "growx, wrap")
                .add(received, "growx")
                .build();
        receiver.on(MessageEvent.class, event ->
                received.setText("收到：" + event.text()));

        JEventPanel sender = Swinglet.panel("fill, insets 16", "[grow,fill]", "[]8[]")
                .add(Swinglet.label("发送面板").subtitle(), "growx, wrap")
                .add(input, "growx, wrap")
                .build();

        JButton send = Swinglet.button("发送").primary().build();
        send.addActionListener(event -> {
            String text = input.getText().strip();
            if (!text.isEmpty()) {
                sender.post(new MessageEvent(text));
                input.setText("");
            }
        });
        sender.add(send, "right");

        JPanel content = Swinglet.hBox(16)
                .add(sender, "grow, push")
                .add(receiver, "grow, push")
                .build();

        Swinglet.frame("EventBus · JEventPanel")
                .size(760, 340)
                .center()
                .content(content)
                .show();
    }
}
