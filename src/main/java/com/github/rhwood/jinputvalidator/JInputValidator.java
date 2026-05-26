/*
 * Copyright (C) 2019, 2022 Randall Wood
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.github.rhwood.jinputvalidator;

import com.github.rhwood.jinputvalidator.Validation.Type;
import com.github.rhwood.jinputvalidator.border.ValidatorBorder;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import javax.swing.InputVerifier;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;
import javax.swing.text.JTextComponent;

/**
 * JInputValidator is an InputVerifier that adds a colored icon and tool tip
 * text indicating validation status to the component being verified.
 *
 * @author Randall Wood
 * @see PredicateValidator
 * @see VerifyingValidator
 */
public abstract class JInputValidator extends InputVerifier {

    /**
     * The border without validation indicators.
     */
    private final Border originalBorder;

    /**
     * The tool tip text without validation indicators.
     */
    private String originalToolTipText = null;

    /**
     * The PropertyChangeSupport for this validator.
     */
    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);

    /**
     * The current validation state of the component being validated.
     */
    private Validation validation;

    /**
     * The previous validation state of the component being validated.
     */
    private Validation oldValidation;

    /**
     * The preferences used by this validator.
     */
    private final JInputValidatorPreferences fPreferences;

    /**
     * The component being validated. (f for "field" to avoid name clash with
     * parameters)
     */
    private final JComponent fComponent;

    /**
     * Flag to prevent re-entrance of {@link #verify(javax.swing.JComponent)}.
     */
    private boolean inVerifyMethod;

    /**
     * Flag indicating if this validator is verifying when
     * {@link #verify(javax.swing.JComponent)} is called.
     * (f for "field" to avoid name clash with parameters)
     */
    private boolean fIsVerifying;

    /**
     * Create a JInputValidator with the default preferences. The validator
     * created with this call listens to all changes to the component if the
     * component is a {@link javax.swing.text.JTextComponent}.
     *
     * @param component the component to attach the validator to; must not be
     *                  null
     */
    protected JInputValidator(final JComponent component) {
        this(component, true, true);
    }

    /**
     * Create a JInputValidator with the default preferences.
     *
     * @param component   the component to attach the validator to; must not be
     *                    null
     * @param onInput     {@code true} if validator to validate on all input;
     *                    {@code false} to validate only on focus change; note
     *                    this has no effect if component is not a
     *                    {@link javax.swing.text.JTextComponent}
     * @param isVerifying {@code true} if validator is to return true or false
     *                    per {@link #verify(javax.swing.JComponent)};
     *                    {@code false} to always return {@code true} for that
     *                    method.
     */
    protected JInputValidator(final JComponent component, final boolean onInput, final boolean isVerifying) {
        this(component, onInput, isVerifying, JInputValidatorPreferences.getPreferences());
    }

    /**
     * Create a JInputValidator with custom preferences.
     *
     * @param component   the component to attach the validator to; must not be
     *                    null
     * @param onInput     {@code true} if validator to validate on all input;
     *                    {@code false} to validate only on focus change; note
     *                    this has no effect if component is not a
     *                    {@link javax.swing.text.JTextComponent}
     * @param isVerifying {@code true} if validator is to return true or false
     *                    per {@link #verify(javax.swing.JComponent)};
     *                    {@code false} to always return {@code true} for that
     *                    method.
     * @param preferences the custom preferences; must not be null
     */
    protected JInputValidator(final JComponent component, final boolean onInput, final boolean isVerifying, final JInputValidatorPreferences preferences) {
        this.fComponent = component;
        originalBorder = this.fComponent.getBorder();
        originalToolTipText = this.fComponent.getToolTipText();
        if (onInput && this.fComponent instanceof JTextComponent) {
            addChangeListener((JTextComponent) this.fComponent, e -> verify(this.fComponent));
        }
        this.fPreferences = preferences;
        this.fIsVerifying = isVerifying;
        validation = getNoneValidation();
        oldValidation = getNoneValidation();
    }

    /**
     * Set if this validator is verifying when
     * {@link #verify(javax.swing.JComponent)} is called. When not verifying
     * {@link #verify(javax.swing.JComponent)} always returns {@code true}.
     * When verifying, that method returns {@code false} if the current
     * {@link Type} is {@link Type#WARNING} or {@link Type#DANGER}.
     *
     * @param isVerifying {@code true} if verifying; {@code false} if not
     */
    public void setVerifying(final boolean isVerifying) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Check if this validator is verifying when
     * {@link #verify(javax.swing.JComponent)} is called.
     *
     * @return {@code true} if verifying; {@code false} if not
     */
    public boolean isVerifying() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Set the tool tip text used when the validation state is
     * {@link Validation.Type#NONE}. If the validation state is NONE when
     * calling this method, the component's tool tip text is changed as well.
     *
     * @param toolTipText the default tool tip text for the component being
     *                    validated
     */
    public void setToolTipText(final String toolTipText) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get the tool tip text used when the validation state is
     * {@link Validation.Type#NONE}.
     *
     * @return the tool tip text
     */
    public String getToolTipText() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get the current validation. This property can be listened to using the
     * property name {@code validation}.
     *
     * @return the current validation; will not be null
     */
    public final Validation getValidation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get the validation object for the current state of the input component.
     *
     * @param input       the component to get the state of
     * @param preferences preferences to use for creating the validation
     * @return the validation for the current state; must never be null
     */
    protected abstract Validation getValidation(JComponent input, JInputValidatorPreferences preferences);

    /**
     * {@inheritDoc}
     *
     * This implementation, besides verifying if focus can change, redraws the
     * component with a re-evaluated validation state. The validation state can
     * be retrieved afterwards using {@link #getValidation()}.
     *
     * @return {@code false} if {@link Validation#getType()} equals
     *         {@link Validation.Type#DANGER} or
     *         {@link Validation.Type#WARNING} and
     *         {@link #fIsVerifying} is {@code true};
     *         otherwise returns {@code true}
     */
    @Override
    public boolean verify(final JComponent input) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get the {@link javax.swing.JComponent} this validator modifies.
     *
     * @return the validated component
     */
    protected JComponent getComponent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get the {@link java.beans.PropertyChangeSupport} supporting this
     * validator.
     *
     * @return the support
     */
    protected PropertyChangeSupport getPropertyChangeSupport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Trims input and removes the leading and trailing
     * {@code <html>} tokens if present.
     *
     * @param input the input to modify
     * @return the modified input or an empty string if input was null
     */
    protected final String trimHtmlTags(final String input) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Create a Validation with type {@link Type#NONE} and with the contents of
     * {@link #getToolTipText()} as the message. Note that the message of a
     * Validation with Type.NONE is not used internally, but this allows a
     * listener to get a Validation with the default tool tip text.
     *
     * @return a new Validation with Type.NONE
     */
    public final Validation getNoneValidation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Add a {@link java.beans.PropertyChangeListener} for all properties.
     *
     * @param listener the listener to add
     */
    public void addPropertyChangeListener(final PropertyChangeListener listener) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Add a {@link java.beans.PropertyChangeListener} for the named property.
     *
     * @param propertyName the property to listen to
     * @param listener the listener to add
     */
    public void addPropertyChangeListener(final String propertyName, final PropertyChangeListener listener) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Remove a {@link java.beans.PropertyChangeListener} for all properties.
     *
     * @param listener the listener to remove
     */
    public void removePropertyChangeListener(final PropertyChangeListener listener) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Remove a {@link java.beans.PropertyChangeListener} for the named
     * property.
     *
     * @param propertyName the property listened to
     * @param listener the listener to remove
     */
    public void removePropertyChangeListener(final String propertyName, final PropertyChangeListener listener) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get the {@link java.beans.PropertyChangeListener}s for all properties.
     *
     * @return the listeners
     */
    public PropertyChangeListener[] getPropertyChangeListeners() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get the {@link java.beans.PropertyChangeListener}s for the named
     * property.
     *
     * @param propertyName the property listened to
     * @return the listeners
     */
    public PropertyChangeListener[] getPropertyChangeListeners(final String propertyName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void addChangeListener(final JTextComponent component, final ChangeListener changeListener) {
        DocumentListener listener = new DocumentListener() {

            private int lastChange = 0;

            private int lastNotifiedChange = 0;

            /**
             * {@inheritDoc}
             */
            @Override
            public void insertUpdate(final DocumentEvent e) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            /**
             * {@inheritDoc}
             */
            @Override
            public void removeUpdate(final DocumentEvent e) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            /**
             * {@inheritDoc}
             */
            @Override
            public void changedUpdate(final DocumentEvent e) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        };
        component.addPropertyChangeListener("document", e -> {
            Document oldDocument = (Document) e.getOldValue();
            Document newDocument = (Document) e.getNewValue();
            if (oldDocument != null) {
                oldDocument.removeDocumentListener(listener);
            }
            if (newDocument != null) {
                newDocument.addDocumentListener(listener);
            }
            listener.changedUpdate(null);
        });
        Document document = component.getDocument();
        if (document != null) {
            document.addDocumentListener(listener);
        }
    }
}
