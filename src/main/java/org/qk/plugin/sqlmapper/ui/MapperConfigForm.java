package org.qk.plugin.sqlmapper.ui;

import com.intellij.ui.JBColor;
import com.intellij.ui.TableUtil;
import com.intellij.ui.ToolbarDecorator;
import com.intellij.ui.table.JBTable;
import com.intellij.util.ui.ColumnInfo;
import com.intellij.util.ui.ListTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableModel;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

/**
 * MapperConfigForm
 *
 * @author Kun Qian
 * @date 2025/9/23 19:45
 */
public class MapperConfigForm {
  public final JPanel main;

  private final JBTable table;
  private final ListTableModel<Item> dataModel;

  public MapperConfigForm(@NotNull MapperConfig config) {
    main = new JPanel(new BorderLayout());

    dataModel = initTableModel(config.getPathPrefix());
    table = createTable(dataModel);
    table.addKeyListener(getKeyAdapter());

    main.add(ToolbarDecorator.createDecorator(table)
            .setAddAction(e -> add())
            .setRemoveAction(e -> delete())
            .disableUpDownActions()
            .createPanel(),
        BorderLayout.CENTER);
  }

  private ListTableModel<Item> initTableModel(List<String> prefixList) {
    ColumnInfo<Item, String> columnInfo =
        new ColumnInfo<>("Mapper Path Prefix") {
          @Override
          public String valueOf(Item item) {
            return item.getValue();
          }

          @Override
          public void setValue(Item item, String value) {
            item.setValue(value);
          }

          @Override
          public boolean isCellEditable(Item item) {
            return true;
          }
        };
    return new ListTableModel<>(new ColumnInfo[] {columnInfo}, prefixList.stream().map(Item::new).collect(Collectors.toList()));
  }

  private JBTable createTable(TableModel model) {
    JBTable table = new JBTable(model);
    table.setRowHeight(25);
    table.setShowGrid(false);
    table.setRowSelectionAllowed(true);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.getTableHeader().setFont(new Font(null, Font.PLAIN, 15));

    table.setDefaultRenderer(String.class, new DefaultTableCellRenderer() {
      @Override
      public void setValue(Object value) {
        if (value == null || ((String) value).isBlank()) {
          setForeground(JBColor.GRAY);
          setText("<Enter Mapper Path>");
        } else {
          setForeground(JBColor.BLACK);
          setText((String) value);
        }
      }
    });
    return table;
  }

  private KeyAdapter getKeyAdapter() {
    return new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == 8) {
          delete();
        }
      }
    };
  }

  private void add() {
    dataModel.addRow(new Item(""));
    TableUtil.editCellAt(table, dataModel.getRowCount() - 1, 0);
  }

  private void delete() {
    int selected = table.getSelectedRow();
    if (selected == -1) return;
    dataModel.removeRow(selected);
    if (dataModel.getRowCount() > 0) {
      int row = Math.max(selected - 1, 0);
      table.setRowSelectionInterval(row, row);
    }
  }

  public boolean isModified(MapperConfig config) {
    List<String> configList = config.getPathPrefix();
    List<String> currentList = dataModel.getItems().stream()
        .map(Item::getValue)
        .filter(StringUtils::isNotBlank)
        .toList();
    if (configList.size() != currentList.size()) return true;

    for (int i = 0; i < configList.size(); i++) {
      if (!currentList.get(i).equals(configList.get(i))) {
        return true;
      }
    }
    return false;
  }

  public void apply(MapperConfig config) {
    config.setPathPrefix(dataModel.getItems().stream()
        .map(Item::getValue)
        .filter(StringUtils::isNotBlank)
        .collect(Collectors.toList()));
  }

  static class Item {
    private String value;

    Item(String value) {
      this.value = value;
    }

    String getValue() {
      return value;
    }

    void setValue(String value) {
      this.value = value;
    }
  }
}
