package com.example.ebooklibrary.model;

/**
 * LiveData event wrapper to avoid duplicate consumption after configuration changes.
 *
 * @param <T> payload type
 */
public class Event<T> {

    private final T content;
    private boolean handled;

    public Event(T content) {
        this.content = content;
    }

    public T getContentIfNotHandled() {
        if (handled) {
            return null;
        }
        handled = true;
        return content;
    }

    public T peek() {
        return content;
    }
}
