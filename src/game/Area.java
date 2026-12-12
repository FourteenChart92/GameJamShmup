package game;

import java.util.Map;
import java.util.HashMap;

import org.joml.Vector3f;

import graphics.*;
import graphics.models.*;
import graphics.lights.*;
import graphics.gui.*;

import audio.*;

import game.two.*;
import game.three.*;

import static game.Game.*;

public abstract class Area
{
	public static final int MIN_RANK = 0;
	public static final int MAX_RANK = -Short.MIN_VALUE * 2;
	
	protected EntityList ships;
	protected EntityList projectiles;
	protected EntityList playerProjectiles;
	protected Player player;
	protected float scroll;
	protected float scrollSpeed;
	protected short spawnIndex;
	protected int rank;
	protected Scene scene;
	protected Decoder decoder;
	protected Camera camera;
	
	public enum State
	{
		TWO,
		THREE,
		CUTSCENE
	}
	
	protected State state;
	
	public Area(Player player, int numShips, int numProjectiles, int numPlayerProjectiles)
	{
		this.player = player;
		ships = new EntityList(numShips);
		projectiles = new EntityList(numProjectiles);
		playerProjectiles = new EntityList(numPlayerProjectiles);
		scroll = 0.0f;
		scrollSpeed = 0.0f;
		rank = MIN_RANK;
		state = State.CUTSCENE;
		scene = scene();
		decoder = decoder();
		camera = camera();
		Game.setPlayer(player);
	}
	
	public void update(double dt)
	{
		scroll += scrollSpeed * dt;
		
		updateLogic(dt);
		updateCollision(dt);
		updateCamera();
	}
	
	public void updateCollision(double dt)
	{
		player.update(dt);
		
		for(int i = 0; i < projectiles.size(); i += 1)
		{
			Projectile p = (Projectile) projectiles.get(i);
			
			if (p == null) continue;
			
			if(!p.isAlive())
			{
				if(!p.indexFreed)
				{
					scene.removeModel(p.getModel());
					projectiles.addAvailableIndex(i);
					p.indexFreed = true;
				}
				
				continue;
			}
			
			p.update(dt);
			
			if(state == State.TWO)
			{
				if(p.get2D().onLevel)
				{
					Node node = p.getModel().getNode(p.getModel().getParentNode());
					
					node.getLocalTransform().translate(0.0f, -p.pos.y, 0.0f);
				}
				
				Entity2D p2d = p.get2D();
				
				if(p2d.onLevel && /* p.pos.y < player.HITBOX_HEIGHT && p.pos.y > -player.HITBOX_HEIGHT && */ p2d.colliding(player.get2D()))
				{
					p.collidedShip();
					player.takeDamage(p.damage);
					
					int sound = audio.loadSound("deathsound.ogg");
					audio.playSound(sound);
				}
			}
			else if(state == State.THREE)
			{
				Entity3D p3d = p.get3D();
				
				if(p3d.colliding(player.get3D()))
				{
					p.collidedShip();
					player.takeDamage(p.damage);
					
					int sound = audio.loadSound("deathsound.ogg");
					audio.playSound(sound);
				}
			}
			
			if(p.pos.z < scroll - 20.0f)
			{
				p.stop();
			}
		}
		
		for(int i = 0; i < ships.size(); i += 1)
		{
			Ship s = (Ship) ships.get(i);
			
			if (s == null) continue;
			
			if(!s.isAlive())
			{
				if(!s.indexFreed)
				{
					scene.removeModel(s.getModel());
					ships.addAvailableIndex(i);
					s.indexFreed = false;
				}
				
				continue;
			}
			
			s.update(dt);
			
			if(state == State.TWO)
			{
				if(s.get2D().onLevel)
				{
					Node node = s.getModel().getNode(s.getModel().getParentNode());
					
					node.getLocalTransform().translate(0.0f, -s.pos.y, 0.0f);
				}
					
				Entity2D s2d = s.get2D();
				
				if(s2d.onLevel && s2d.colliding(player.get2D()))
				{
					int sound = audio.loadSound("deathsound.ogg");
					audio.playSound(sound);
					
					player.takeDamage(100);
				}
			}
			else if(state == State.THREE)
			{
				Entity3D s3d = s.get3D();
				
				if(s3d.colliding(player.get3D()))
				{
					int sound = audio.loadSound("deathsound.ogg");
					audio.playSound(sound);
					
					player.takeDamage(100);
				}
			}
			
			if(s.pos.z < scroll - 30.0f)
			{
				s.stop();
			}
		}
		
		for(int i = 0; i < playerProjectiles.size(); i += 1)
		{
			Projectile p = (Projectile) playerProjectiles.get(i);
			
			if (p == null) continue;
			
			if(!p.isAlive())
			{
				if(!p.indexFreed)
				{
					scene().removeModel(p.getModel());
					playerProjectiles.addAvailableIndex(i);
					p.indexFreed = true;
				}
				
				continue;
			}
			
			p.update(dt);
			
			if(state == State.TWO)
			{
				if(true)
				{
					Node node = p.getModel().getNode(p.getModel().getParentNode());
					
					node.getLocalTransform().translate(0.0f, -p.pos.y / 2, 0.0f);
				}
			}
			
			for(int ii = 0; ii < ships.size(); ii += 1)
			{
				Ship s = (Ship) ships.get(ii);
				
				if (s == null) continue;
				
				if(!s.isAlive())
				{
					if(!s.indexFreed)
					{
						scene.removeModel(s.getModel());
						ships.addAvailableIndex(ii);
						s.indexFreed = true;
					}
					
					continue;
				}
				
				if(state == State.TWO)
				{	
					Entity2D p2d = p.get2D();
					Entity2D s2d = s.get2D();
					
					if(s2d.onLevel && p2d.getHitbox().colliding(s2d.getHitbox()))
					{	
						p.collidedShip();
						s.takeDamage(p.damage);
						
						if(s.health <= 0)
						{
							updateScore(s.getScore());
						}
						else
						{
							updateScore(10);
						}
					}
				}
				else if(state == State.THREE)
				{
					Entity3D p3d = p.get3D();
					Entity3D s3d = s.get3D();
					
					if(p3d.colliding(s3d))
					{
						p.collidedShip();
						s.takeDamage(p.damage);
						
						if(s.health <= 0)
						{
							updateScore(s.getScore());
						}
						else
						{
							updateScore(10);
						}
					}
				}
			}
			
			if(state == State.TWO && p.pos.z > scroll + 20.0f)
			{
				p.stop();
			}
			else if(state == State.THREE && p.pos.z > scroll + 50.0f)
			{
				p.stop();
			}
		}
	}
	
	/*
		This method is subject to change depending on whether or not we want to move the screen to either side slightly to follow the player (in 2D specifically, 3D kinda has to follow)
		
		I think the camera should stay locked on the x axis because:
			a) I'm lazy
			b) Radiant Silvergun doesn't move the camera along the x axis
			c) I want to have the Radiant Silvergun aspect ratio (for gameplay)
			
		but go ahead and change it if you want to
		
		-
		
		This is completely reasonable, we have quite a bit of horizontal screen space already
	*/
	
	public void updateCamera()
	{	
		if(state == State.TWO)
		{
			camera.position.x = 0.0f;
			camera.position.y = 50.0f;
			camera.position.z = scroll;
			if (camera.pitch != -90.0f) camera.setPitch(-90.0f);
			if (camera.yaw != 90.0f) camera.setYaw(90.0f);
		}
		else if(state == State.THREE)
		{
			camera.position.x = player.pos.x / 2.0f;
			camera.position.y = player.pos.y / 2.0f;
			camera.position.z = player.pos.z - 20.0f;
			if (camera.pitch != 0.0f) camera.setPitch(0.0f);
			if (camera.yaw != 90.0f) camera.setYaw(90.0f);
		}
	}
	
	public abstract void updateScore(int deltaScore);
	
	public abstract void updateLogic(double dt);
	
	public abstract void processInput(int key);
}