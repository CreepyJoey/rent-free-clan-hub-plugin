package com.clanhub.ui;

import com.clanhub.ClanModels.ChallengeInfo;
import java.awt.Image;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import net.runelite.api.Skill;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.util.AsyncBufferedImage;
import net.runelite.client.util.ImageUtil;

public final class IconHelper
{
    private IconHelper()
    {
    }

    public static Skill resolveSkill(String skillName)
    {
        if (skillName == null || skillName.isBlank())
        {
            return null;
        }
        String normalized = skillName.trim().toUpperCase().replace(" ", "_");
        for (Skill s : Skill.values())
        {
            if (s.name().equals(normalized) || s.getName().equalsIgnoreCase(skillName.trim()))
            {
                return s;
            }
        }
        return null;
    }

    public static void applyChallengeIcon(
        JLabel label,
        ChallengeInfo challenge,
        SkillIconManager skillIconManager,
        ItemManager itemManager,
        int size
    )
    {
        if (challenge == null)
        {
            label.setIcon(null);
            return;
        }
        if ("SKILL".equalsIgnoreCase(challenge.getKind()))
        {
            Skill skill = resolveSkill(challenge.getTargetName());
            if (skill != null && skillIconManager != null)
            {
                BufferedImage img = skillIconManager.getSkillImage(skill);
                if (img != null)
                {
                    Image scaled = ImageUtil.resizeImage(img, size, size);
                    label.setIcon(new ImageIcon(scaled));
                    return;
                }
            }
        }
        if (challenge.getIconItemId() != null && challenge.getIconItemId() > 0 && itemManager != null)
        {
            AsyncBufferedImage itemImg = itemManager.getImage(challenge.getIconItemId());
            itemImg.addTo(label);
        }
    }
}
