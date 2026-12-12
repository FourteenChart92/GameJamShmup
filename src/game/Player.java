package game;

import org.joml.*;

import java.lang.Math;

import graphics.models.*;

import game.two.*;
import game.three.*;

import data.entities.projectiles.*;

import static game.Game.*;

public class Player extends Ship
{
	public static final float SPEED = 30.0f; // m/s
	public static final float HITBOX_WIDTH = 2.5f; // metres
	public static final float HITBOX_HEIGHT = 1.5f;
	public static final float HITBOX_DEPTH = 5.0f;
	
	int danger1;
	int danger2;
	int danger3;
	int danger4;
	int danger5;
	int danger6;
	int danger7;
	int danger8;
	int danger9;
	int danger0;
	
	Vector3f velocity;
	
	public Player(Vector3f pos)
	{
		super(new Player2D(new Vector2f(pos.x, pos.z)), new Player3D(pos), decoder().importModel("player/player.rsr"), null, 1);
		
		this.pos = pos;
		model.setAnimation(new PlayerAnimation(this.pos, this.rot));
		
		danger1 = audio().loadSound("danger.ogg");
		danger2 = audio().loadSound("danger.ogg");
		danger3 = audio().loadSound("danger.ogg");
		danger4 = audio().loadSound("danger.ogg");
		danger5 = audio().loadSound("danger.ogg");
		danger6 = audio().loadSound("danger.ogg");
		danger7 = audio().loadSound("danger.ogg");
		danger8 = audio().loadSound("danger.ogg");
		danger9 = audio().loadSound("danger.ogg");
		danger0 = audio().loadSound("danger.ogg");
		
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
	
	double shotCooldown = 0.0;
	byte currentDanger = 1;
	
	public void shoot()
	{
		if (shotCooldown > 0.0) return;
		
		TestProjectile p = new TestProjectile(new Vector3f(pos.x, pos.y, pos.z + 5f));
		p.start();
		
		playerProjectiles().add(p);
		scene().addModel(p.getModel());
		
		shotCooldown = 0.5;
		
		switch(currentDanger)
		{
			case 1: audio().playSound(danger1); break;
			case 2: audio().playSound(danger2); break;
			case 3: audio().playSound(danger3); break;
			case 4: audio().playSound(danger4); break;
			case 5: audio().playSound(danger5); break;
			case 6: audio().playSound(danger6); break;
			case 7: audio().playSound(danger7); break;
			case 8: audio().playSound(danger8); break;
			case 9: audio().playSound(danger9); break;
			case 10: audio().playSound(danger0); currentDanger = 0; break;
		}
		
		currentDanger += 1;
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
		if (shotCooldown > 0.0) shotCooldown -= dt;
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
				return new Matrix4f().translate(pos).rotate(rot.x, 1.0f, 0.0f, 0.0f).rotate(rot.y, 0.0f, 1.0f, 0.0f).rotate(rot.z, 0.0f, 0.0f, 1.0f).scale(0.5f);
				
				// if (state() != Area.State.TWO) return new Matrix4f().translate(pos).rotate(rot.x, 1.0f, 0.0f, 0.0f).rotate(rot.y, 0.0f, 1.0f, 0.0f).rotate(rot.z, 0.0f, 0.0f, 1.0f);
				// else return new Matrix4f().translate(pos.x, 0.0f, pos.z).rotate(rot.x, 1.0f, 0.0f, 0.0f).rotate(rot.y, 0.0f, 1.0f, 0.0f).rotate(rot.z, 0.0f, 0.0f, 1.0f);
			}
			
			return new Matrix4f();
		}
	}
}