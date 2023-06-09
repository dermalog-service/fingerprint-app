package com.ba.fingerprint.utils;

import javafx.scene.control.TextField;

public class AccountTextField extends TextField {
    private final StringBuffer textStr = new StringBuffer();

    private boolean isAccountNumber;
    private boolean isCardNumber;
    private boolean isMobileNumber;

    public void isAccountNumber(boolean isAccount) {
        isShouldSetEmptyText(this.isAccountNumber);

        this.isAccountNumber = isAccount;
        this.isCardNumber = false;
        this.isMobileNumber = false;
    }

    public void isCardNumber(boolean isCardNumber) {
        isShouldSetEmptyText(this.isCardNumber);

        this.isCardNumber = isCardNumber;
        this.isMobileNumber = false;
        this.isAccountNumber = false;
    }

    public void isMobileNumber(boolean isMobileNumber) {
        isShouldSetEmptyText(this.isMobileNumber);

        this.isMobileNumber = isMobileNumber;
        this.isAccountNumber = false;
        this.isCardNumber = false;
    }

    private void isShouldSetEmptyText(boolean isNotEmpty) {
        if (!isNotEmpty) {
            setText("");
        }
    }

    @Override
    public void replaceText(int start, int end, String text) {
        if (validate(text)) {
            textStr.replace(start, end, text);
            if (text.isEmpty()) {
                updateInputText(start, end, text);
            } else {
                if (replaceTask(start, end, text)) return;
                updateInputText(start, end, text);
            }
        }
    }

    private boolean replaceTask(int start, int end, String text) {
        if (isMobileNumber) {
            updateInputText(start, end, text);
            return true;
        }

        if (isCardNumber) {
            if (start > 3 && start < 7) {
                updateInputText(start, end, "*");
            } else {
                updateInputText(start, end, text);
            }
            return true;
        }

        if (isAccountNumber) {
            if (start > 3 && start < 7) {
                updateInputText(start, end, "*");
            } else {
                updateInputText(start, end, text);
            }
            return true;
        }
        return false;
    }

    private void updateInputText(int start, int end, String text) {
        super.replaceText(start, end, text);
    }

//    @Override
//    public void deleteText(int start, int end) {
//      //  this.textStr.delete(start, end);
//        super.deleteText(start, end);
//    }


    public String getInputText() {
        return textStr.toString().trim();
    }

    private boolean validate(String text) {
        return text.matches("[0-9]*");
    }
}
