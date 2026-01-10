package com.williamdeclercq.questsystem.models;

import java.util.UUID;

public class PlayerQuest {
    
    private final UUID playerId;
    private final Quest quest;
    private int progress;
    private boolean completed;
    private long startTime;
    
    public PlayerQuest(UUID playerId, Quest quest) {
        this.playerId = playerId;
        this.quest = quest;
        this.progress = 0;
        this.completed = false;
        this.startTime = System.currentTimeMillis();
    }
    
    public UUID getPlayerId() {
        return playerId;
    }
    
    public Quest getQuest() {
        return quest;
    }
    
    public int getProgress() {
        return progress;
    }
    
    public void addProgress(int amount) {
        this.progress += amount;
        if (this.progress >= quest.getTargetAmount()) {
            this.progress = quest.getTargetAmount();
        }
    }
    
    public boolean isCompleted() {
        return completed;
    }
    
    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public int getProgressPercentage() {
        return (int) ((double) progress / quest.getTargetAmount() * 100);
    }
    
    public boolean canComplete() {
        return progress >= quest.getTargetAmount() && !completed;
    }
}
