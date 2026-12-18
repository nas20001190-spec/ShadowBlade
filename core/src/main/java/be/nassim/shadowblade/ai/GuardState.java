package be.nassim.shadowblade.ai;

import be.nassim.shadowblade.entity.Guard;
import com.badlogic.gdx.ai.fsm.State;
import com.badlogic.gdx.ai.msg.Telegram;

public enum GuardState implements State<Guard> {

    PATROL {
        @Override
        public void update(Guard guard) {
            if (guard.seesPlayer()) {
                guard.getStateMachine().changeState(ALERT);
                return;
            }
            if (guard.hearsPlayer()) {
                guard.getStateMachine().changeState(INVESTIGATE);
                return;
            }
            guard.patrol();
            boolean buddyMissing = guard.consumeBuddyMissing();
            boolean alarm = guard.consumeAlarm();
            if (buddyMissing || alarm) {
                guard.getStateMachine().changeState(SUSPICIOUS);
            }
        }
    },

    SUSPICIOUS {
        @Override
        public void enter(Guard guard) {
            guard.becomeSuspicious();
        }

        @Override
        public void update(Guard guard) {
            guard.consumeAlarm();
            if (guard.seesPlayer()) {
                guard.getStateMachine().changeState(ALERT);
                return;
            }
            if (guard.hearsPlayer()) {
                guard.getStateMachine().changeState(INVESTIGATE);
                return;
            }
            guard.patrol();
        }
    },

    INVESTIGATE {
        @Override
        public void enter(Guard guard) {
            guard.becomeSuspicious();
            boolean fromAlert = guard.getStateMachine().getPreviousState() == ALERT;
            guard.beginInvestigation(!fromAlert);
        }

        @Override
        public void update(Guard guard) {
            guard.consumeAlarm();
            if (guard.seesPlayer()) {
                guard.getStateMachine().changeState(ALERT);
                return;
            }
            if (guard.hearsPlayer()) {
                guard.updateInvestigationTarget();
            }
            if (guard.investigate()) {
                guard.getStateMachine().changeState(SUSPICIOUS);
            }
        }
    },

    ALERT {
        @Override
        public void enter(Guard guard) {
            guard.becomeSuspicious();
            guard.stopMoving();
        }

        @Override
        public void update(Guard guard) {
            guard.consumeAlarm();
            if (!guard.seesPlayer()) {
                guard.getStateMachine().changeState(INVESTIGATE);
            }
        }
    };

    @Override
    public void enter(Guard guard) {
    }

    @Override
    public void update(Guard guard) {
    }

    @Override
    public void exit(Guard guard) {
    }

    @Override
    public boolean onMessage(Guard guard, Telegram telegram) {
        return false;
    }
}
