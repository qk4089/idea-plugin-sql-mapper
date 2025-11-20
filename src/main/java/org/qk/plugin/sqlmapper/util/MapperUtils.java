package org.qk.plugin.sqlmapper.util;

import com.intellij.openapi.project.Project;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.psi.xml.XmlFile;
import com.intellij.util.xml.DomFileElement;
import com.intellij.util.xml.DomManager;
import com.intellij.util.xml.DomService;
import java.util.Collection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.qk.plugin.sqlmapper.dom.Mapper;

/**
 * MapperUtils
 *
 * @author Kun Qian
 * @date 2025/10/17 19:25
 */
public final class MapperUtils {
  @NotNull
  public static String getNamespace(@NotNull Mapper mapper) {
    String ns = mapper.getNamespace().getStringValue();
    return null == ns ? "" : ns;
  }

  @Nullable
  public static DomFileElement<Mapper> findDomElement(@NotNull XmlFile xmlFile) {
    return DomManager.getDomManager(xmlFile.getProject()).getFileElement(xmlFile, Mapper.class);
  }

  @NotNull
  public static Collection<DomFileElement<Mapper>> findDomElements(@NotNull Project project) {
    return DomService.getInstance().getFileElements(Mapper.class, project, GlobalSearchScope.allScope(project));
  }

  @NotNull
  public static Collection<DomFileElement<Mapper>> findDomElements(@NotNull Project project, @Nullable String namespace) {
    return findDomElements(project).stream()
        .filter(element -> getNamespace(element.getRootElement()).equals(namespace))
        .toList();
  }
}
