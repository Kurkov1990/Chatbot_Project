package com.bot.telegram;

public class UserSession {
    private State state = State.START;

    public State getState() {
        return state;
    }

    public void setState(State s) {
        this.state = s;
    }
}
