package game;

import org.joml.*;

import game.two.*;
import game.three.*;

import static game.Game.*;

public class Player extends Ship
{
	public static final float SPEED = 15.0f; // m/s
	public static final float HITBOX_WIDTH = 2.5f; // metres
	public static final float HITBOX_HEIGHT = 2.5f;
	public static final float HITBOX_DEPTH = 5.0f;
	
	Vector3f velocity;
	
	public Player(Vector3f pos, boolean player1)
	{
		super(new Player2D(new Vector2f(pos.x, pos.z)), new Player3D(pos), (player1) ? getDecoder().importModel("player/player1.rsr") : getDecoder().importModel("player/player2.rsr"), null, 1);
		
		velocity = new Vector3f(0.0f);
	}
	
	@Override
	public void update(double dt)
	{
		updateLogic(dt);
		
		velocity.mul(dt);
		
		pos.add(velocity);
		
		entity2d.updatePos(pos, rot);
		entity3d.updatePos(pos, rot);
		
		model.update(dt);
	}
}