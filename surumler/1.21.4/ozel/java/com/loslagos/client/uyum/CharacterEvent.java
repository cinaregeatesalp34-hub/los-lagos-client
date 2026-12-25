package com.loslagos.client.uyum;

/** 1.21.9 öncesi için: 1.21.9'daki karakter olayının karşılığı. */
public record CharacterEvent(int codepoint, int modifiers) {
    public String codepointAsString() {
        return Character.toString(codepoint);
    }
}
