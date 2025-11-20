package org.qk.plugin.sqlmapper.dom;

import static org.qk.plugin.sqlmapper.CommonConstants.*;

import com.intellij.util.xml.*;
import com.intellij.util.xmlb.annotations.Tag;
import java.util.List;

/**
 * Mapper
 *
 * @author Kun Qian
 * @date 2025/10/11 18:15
 */
public interface Mapper extends DomElement {
  @Required
  @Attribute(MAPPER_ROOT_ATTRIBUTE)
  GenericAttributeValue<String> getNamespace();

  @SubTagsList({MAPPER_NODE_SELECT, MAPPER_NODE_INSERT, MAPPER_NODE_UPDATE, MAPPER_NODE_DELETE})
  List<IdDomElement> getStatements();

  @SubTagList(MAPPER_NODE_SELECT)
  List<Select> getSelects();

  @SubTagList(MAPPER_NODE_INSERT)
  List<Insert> getInserts();

  @SubTagList(MAPPER_NODE_UPDATE)
  List<Update> getUpdates();

  @SubTagList(MAPPER_NODE_DELETE)
  List<Delete> getDeletes();

  interface IdDomElement extends DomElement {
    @Required
    @Attribute(MAPPER_NODE_ATTRIBUTE)
    GenericAttributeValue<String> getId();
  }

  @Tag(MAPPER_NODE_SELECT)
  interface Select extends IdDomElement {}

  @Tag(MAPPER_NODE_INSERT)
  interface Insert extends IdDomElement {}

  @Tag(MAPPER_NODE_UPDATE)
  interface Update extends IdDomElement {}

  @Tag(MAPPER_NODE_DELETE)
  interface Delete extends IdDomElement {}
}
