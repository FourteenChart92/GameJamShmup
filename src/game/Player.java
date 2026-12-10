package game;

import org.joml.*;

import java.lang.Math;

import graphics.models.*;

import game.two.*;
import game.three.*;

import static game.Game.*;

public class Player extends Ship
{
	public static final float SPEED = 30.0f; // m/s
	public static final float HITBOX_WIDTH = 2.5f; // metres
	public static final float HITBOX_HEIGHT = 2.5f;
	public static final float HITBOX_DEPTH = 5.0f;
	
	Vector3f velocity;
	
	public Player(Vector3f pos)
	{
		super(new Player2D(new Vector2f(pos.x, pos.z)), new Player3D(pos), decoder().importModel("player/player.rsr"), null, 1);
		
		this.pos = pos;
		model.setAnimation(new PlayerAnimation(this.pos, this.rot));
		
		velocity = new Vector3f(0.0f);
	}
	
	public void right()
	{
		velocity.x -= 1;
	}
	
	public void left()
	{
		velocity.x += 1;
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
		
		if (velocity.x >= 1.0f || velocity.x <= -1.0f || velocity.y >= 1.0f || velocity.y <= -1.0f || velocity.z >= 1.0f || velocity.z <= -1.0f) velocity.normalize().mul((float) dt * SPEED);
		
		pos.add(velocity);
		velocity.x = 0.0f;
		velocity.y = 0.0f;
		velocity.z = 0.0f;
		pos.z += scrollSpeed() * dt;
		pos.x = Math.max(Math.min(pos.x, 25.0f), -25.0f);
		pos.y = Math.max(Math.min(pos.y, 14.0f), -14.0f);
		pos.z = Math.max(Math.min(pos.z, 17.5f + scroll()), -17.5f + scroll());
		
		entity2d.updatePos(pos, rot);
		entity3d.updatePos(pos, rot);
		
		model.update(dt);
	}
	
	@Override
	public void updateLogic(double dt)
	{
		// not sure what to put here yet
	}
	
	private class PlayerAnimation extends Animation
	{
		Vector3f pos, rot;
		
		public PlayerAnimation(Vector3f pos, Vector3f rot)
		{
			super(null, 1.0);
			
			this.pos = pos;
			this.rot = rot;
		}
		
		@Override
		public Matrix4f getTransform(String name)
		{
			if(name.equals("player"))
			{
				if (state() != Area.State.TWO) return new Matrix4f().translate(pos).rotate(rot.x, 1.0f, 0.0f, 0.0f).rotate(rot.y, 0.0f, 1.0f, 0.0f).rotate(rot.z, 0.0f, 0.0f, 1.0f);
				else return new Matrix4f().translate(pos.x, 0.0f, pos.z).rotate(rot.x, 1.0f, 0.0f, 0.0f).rotate(rot.y, 0.0f, 1.0f, 0.0f).rotate(rot.z, 0.0f, 0.0f, 1.0f);
			}
			
			return new Matrix4f();
		}
	}
}