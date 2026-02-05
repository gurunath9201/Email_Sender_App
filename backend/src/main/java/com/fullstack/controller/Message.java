package com.fullstack.controller;

import java.util.List;

public class Message {

    private String from;
    private String content;
    private List<String> files;
    private String subjects;

    // ---------- CONSTRUCTORS ----------

    public Message() {
    }

    public Message(String from, String content, List<String> files, String subjects) {
        this.from = from;
        this.content = content;
        this.files = files;
        this.subjects = subjects;
    }

    // ---------- GETTERS & SETTERS ----------

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<String> getFiles() {
        return files;
    }

    public void setFiles(List<String> files) {
        this.files = files;
    }

    public String getSubjects() {
        return subjects;
    }

    public void setSubjects(String subjects) {
        this.subjects = subjects;
    }

    // ---------- BUILDER IMPLEMENTATION ----------

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private String from;
        private String content;
        private List<String> files;
        private String subjects;

        public Builder from(String from) {
            this.from = from;
            return this;
        }

        public Builder content(String content) {
            this.content = content;
            return this;
        }

        public Builder files(List<String> files) {
            this.files = files;
            return this;
        }

        public Builder subjects(String subjects) {
            this.subjects = subjects;
            return this;
        }

        public Message build() {
            return new Message(from, content, files, subjects);
        }
    }

    // ---------- TO STRING ----------

    @Override
    public String toString() {
        return "Message [from=" + from +
               ", content=" + content +
               ", files=" + files +
               ", subjects=" + subjects + "]";
    }
}
