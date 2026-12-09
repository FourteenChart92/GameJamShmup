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
		super(new Player2D(new Vector2f(pos.x, pos.z)), new Player3D(pos), (player1) ? decoder().importModel("player/player1.rsr") : decoder().importModel("player/player2.rsr"), null, 1);
		
		velocity = new Vector3f(0.0f);
	}
	
	public void right()
	{
		velocity.x += 1;
	}
	
	public void left()
	{
		velocity.x -= 1;
	}
	
	public void up()
	{
		velocity.y += 1;
	}
	
	public void down()
	{
		velocity.y -= 1;
	}
		
	public void forward()
	{
		velocity.z += 1;
	}
	
	public void backward()
	{
		velocity.z -= 1;
	}
	
	public void shoot()
	{
		
	}
	
	@Override
	public void update(double dt)
	{
		updateLogic(dt);
		
		velocity.normalize().mul((float) dt * SPEED);
		
		pos.add(velocity);
		pos.z += scrollSpeed() * dt;
		
		entity2d.updatePos(pos, rot);
		entity3d.updatePos(pos, rot);
		
		model.update(dt);
	}
	
	@Override
	public void updateLogic(double dt)
	{
		// not sure what to put here yet
	}
}