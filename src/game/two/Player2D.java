package game.two;

import org.joml.*;

import game.Player;

public class Player2D extends Entity2D
{
	public Player2D(Vector2f pos)
	{
		super(pos, new Hitbox2D[] {new Hitbox2D(pos, new Vector2f(0.0f), 0.0f, Player.HITBOX_WIDTH, Player.HITBOX_DEPTH)});
	}
}