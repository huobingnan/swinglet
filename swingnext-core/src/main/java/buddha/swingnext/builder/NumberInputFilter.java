package buddha.swingnext.builder;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.util.regex.Pattern;

/**
 * 只允许数字、可选负号和小数点的 {@link DocumentFilter}。
 *
 * <p>仅支持 {@code .} 作为小数点，不支持千分位和其他字符。允许输入中间态（例如
 * {@code "-"}、{@code "."}、{@code "12."}），最终值由使用方解析；被拒绝的编辑不会
 * 改变输入框现有内容。</p>
 */
final class NumberInputFilter extends DocumentFilter {

    private final Pattern allowed;

    NumberInputFilter(int maxFractionDigits, boolean allowNegative) {
        if (maxFractionDigits < 0) {
            throw new IllegalArgumentException("maxFractionDigits must not be negative");
        }
        String sign = allowNegative ? "-?" : "";
        String digits = maxFractionDigits == 0
                ? "\\d*"
                : "\\d*(?:\\.\\d{0," + maxFractionDigits + "})?";
        this.allowed = Pattern.compile(sign + digits);
    }

    @Override
    public void insertString(FilterBypass feedback, int offset, String text, AttributeSet attributes)
            throws BadLocationException {
        replace(feedback, offset, 0, text, attributes);
    }

    @Override
    public void replace(FilterBypass feedback, int offset, int length, String text,
                        AttributeSet attributes) throws BadLocationException {
        String inserted = text == null ? "" : text;
        String current = feedback.getDocument().getText(0, feedback.getDocument().getLength());
        StringBuilder candidate = new StringBuilder(current);
        candidate.replace(offset, offset + length, inserted);

        if (allowed.matcher(candidate).matches()) {
            feedback.replace(offset, length, text, attributes);
        }
    }

    @Override
    public void remove(FilterBypass feedback, int offset, int length) throws BadLocationException {
        // 删除始终允许，避免用户无法清空输入框
        feedback.remove(offset, length);
    }
}
