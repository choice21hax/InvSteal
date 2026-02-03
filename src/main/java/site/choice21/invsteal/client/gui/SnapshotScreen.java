package site.choice21.invsteal.client.gui;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ElementListWidget;
import net.minecraft.text.Text;
import site.choice21.invsteal.util.SnapshotManager;

import java.io.File;
import java.util.List;

public class SnapshotScreen extends Screen {
    private SnapshotListWidget list;

    public SnapshotScreen() {
        super(Text.of("Inventory Snapshots"));
    }

    @Override
    protected void init() {
        // height of list is total height - top padding (32) - bottom padding (32)
        // y (top) is 32
        this.list = new SnapshotListWidget(this.client, this.width, this.height - 64, 32, 24); 
        this.addDrawableChild(this.list);
        
        this.addDrawableChild(ButtonWidget.builder(Text.of("Close"), button -> this.close())
                .dimensions(this.width / 2 - 100, this.height - 28, 200, 20)
                .build());
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        this.list.render(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 15, 0xFFFFFF);
    }

    class SnapshotListWidget extends ElementListWidget<SnapshotListWidget.SnapshotEntry> {
        public SnapshotListWidget(MinecraftClient client, int width, int height, int y, int itemHeight) {
            super(client, width, height, y, itemHeight);
            refresh();
        }

        public void refresh() {
            this.clearEntries();
            List<File> files = SnapshotManager.getSnapshots();
            for (File file : files) {
                this.addEntry(new SnapshotEntry(file));
            }
        }

        @Override
        public int getRowWidth() {
            return 300;
        }

        class SnapshotEntry extends ElementListWidget.Entry<SnapshotEntry> {
            private final File file;
            private final ButtonWidget loadButton;
            private final ButtonWidget deleteButton;

            public SnapshotEntry(File file) {
                this.file = file;
                this.loadButton = ButtonWidget.builder(Text.of("Load"), button -> {
                    SnapshotManager.loadSnapshot(file);
                    SnapshotScreen.this.close();
                }).dimensions(0, 0, 50, 20).build();

                this.deleteButton = ButtonWidget.builder(Text.of("X"), button -> {
                    SnapshotManager.deleteSnapshot(file);
                    SnapshotListWidget.this.refresh();
                }).dimensions(0, 0, 20, 20).build();
            }

            @Override
            public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
                context.drawText(SnapshotScreen.this.textRenderer, file.getName(), x + 5, y + 6, 0xFFFFFF, false);
                
                this.loadButton.setX(x + entryWidth - 75);
                this.loadButton.setY(y + 2);
                this.loadButton.render(context, mouseX, mouseY, tickDelta);

                this.deleteButton.setX(x + entryWidth - 22);
                this.deleteButton.setY(y + 2);
                this.deleteButton.render(context, mouseX, mouseY, tickDelta);
            }

            @Override
            public List<? extends Element> children() {
                return ImmutableList.of(this.loadButton, this.deleteButton);
            }

            @Override
            public List<? extends Selectable> selectableChildren() {
                return ImmutableList.of(this.loadButton, this.deleteButton);
            }
        }
    }
}
