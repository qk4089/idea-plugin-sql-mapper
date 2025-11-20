package org.qk.plugin.sqlmapper.provider.extensions;

import com.intellij.codeInsight.CodeInsightBundle;
import com.intellij.codeInsight.daemon.RelatedItemLineMarkerInfo;
import com.intellij.codeInsight.hint.HintManager;
import com.intellij.codeInsight.hint.HintUtil;
import com.intellij.codeInsight.navigation.NavigationGutterIconBuilder;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.psi.PsiElement;
import com.intellij.ui.awt.RelativePoint;
import java.awt.event.MouseEvent;
import java.util.Objects;
import java.util.Optional;
import javax.swing.*;
import org.jetbrains.annotations.NotNull;

/**
 * Display error hint when clicking the gutter which the target is empty
 *
 * @author Kun Qian
 * @date 2025/11/5 19:26
 */
public class SafeNavigationGutterIconBuilder<T extends PsiElement> extends NavigationGutterIconBuilder<T> {
  protected SafeNavigationGutterIconBuilder(@NotNull Icon icon) {
    super(icon, DEFAULT_PSI_CONVERTOR, PSI_GOTO_RELATED_ITEM_PROVIDER);
  }

  public static @NotNull SafeNavigationGutterIconBuilder<PsiElement> create(@NotNull Icon icon) {
    return new SafeNavigationGutterIconBuilder<>(icon);
  }

  @Override
  public @NotNull RelatedItemLineMarkerInfo<PsiElement> createLineMarkerInfo(@NotNull PsiElement element) {
    RelatedItemLineMarkerInfo<PsiElement> markerInfo = super.createLineMarkerInfo(element);
    return new RelatedItemLineMarkerInfo<>(
        Objects.requireNonNull(markerInfo.getElement()),
        markerInfo.getElement().getTextRange(),
        markerInfo.getIcon(),
        psi -> null,
        Optional.ofNullable(markerInfo.getNavigationHandler()).orElseGet(() -> this::showErrorHint),
        myAlignment,
        this::computeGotoTargets);
  }

  private void showErrorHint(MouseEvent e, @NotNull PsiElement element) {
    Editor editor = FileEditorManager.getInstance(element.getProject()).getSelectedTextEditor();
    if (editor == null) {
      return;
    }

    JComponent label = HintUtil.createErrorLabel(CodeInsightBundle.message("goto.implementation.notFound"));
    label.setBorder(HintUtil.createHintBorder());
    int flags = HintManager.HIDE_BY_ANY_KEY | HintManager.HIDE_BY_TEXT_CHANGE | HintManager.HIDE_BY_SCROLLING;
    HintManager.getInstance().showHint(label, new RelativePoint(e), flags, 0);
  }
}
