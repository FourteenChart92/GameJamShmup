package game.two;

import org.joml.*;

import game.Player;

public class Player2D extends Entity2D
{
	// I don't yet know exactly what to put here
	
	public Player2D(Vector2f pos)
	{
		super(pos, new Hitbox2D(pos, Player.HITBOX_WIDTH, Player.HITBOX_DEPTH, 0.0f));
	}
}