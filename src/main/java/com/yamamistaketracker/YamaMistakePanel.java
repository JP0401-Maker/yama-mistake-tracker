package com.yamamistaketracker;

import java.awt.BorderLayout;
import java.awt.Color;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

final class YamaMistakePanel extends PluginPanel
{
	private final JLabel status = new JLabel("No fight recorded yet.");
	private final JPanel list = new JPanel();

	YamaMistakePanel()
	{
		setLayout(new BorderLayout(0, 8));
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		JLabel title = new JLabel("Yama mistakes");
		title.setForeground(Color.WHITE);
		title.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));

		status.setForeground(Color.LIGHT_GRAY);

		JPanel header = new JPanel(new BorderLayout());
		header.setBackground(ColorScheme.DARK_GRAY_COLOR);
		header.add(title, BorderLayout.NORTH);
		header.add(status, BorderLayout.SOUTH);

		list.setLayout(new javax.swing.BoxLayout(list, javax.swing.BoxLayout.Y_AXIS));
		list.setBackground(ColorScheme.DARK_GRAY_COLOR);

		add(header, BorderLayout.NORTH);
		add(list, BorderLayout.CENTER);
	}

	void showFight(boolean fightActive, List<String> lines)
	{
		SwingUtilities.invokeLater(() ->
		{
			status.setText(fightActive ? "Current fight" : "Last fight");
			list.removeAll();
			if (lines == null || lines.isEmpty())
			{
				JLabel empty = new JLabel("No mistakes recorded.");
				empty.setForeground(Color.LIGHT_GRAY);
				list.add(empty);
			}
			else
			{
				for (String line : lines)
				{
					JLabel row = new JLabel("<html><body style='width:180px'>" + escape(line) + "</body></html>");
					row.setForeground(Color.WHITE);
					row.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
					list.add(row);
				}
			}
			list.revalidate();
			list.repaint();
		});
	}

	void clear()
	{
		SwingUtilities.invokeLater(() ->
		{
			status.setText("No fight recorded yet.");
			list.removeAll();
			list.revalidate();
			list.repaint();
		});
	}

	private static String escape(String text)
	{
		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}
