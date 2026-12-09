package game.three;

import org.joml.*;

import game.Player;

public class Player3D extends Entity3D
{
	public Player3D(Vector3f pos)
	{
		super(pos, new Hitbox3D(pos, Player.HITBOX_WIDTH, Player.HITBOX_HEIGHT, Player.HITBOX_DEPTH, new Vector3f(0.0f)));
	}
}