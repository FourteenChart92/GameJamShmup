package game;

import org.joml.*;

import graphics.models.*;

import game.two.*;
import game.three.*;

public abstract class Entity
{
	boolean indexFreed;
	boolean isAlive;
	boolean dying;
	double timeLeft;
	Model3D model;
	Vector3f pos;
	Vector3f rot;
	Path path;
	
	Entity2D entity2d;
	Entity3D entity3d;
	
	public Entity(Entity2D entity2d, Entity3D entity3d, Model3D model, Path path)
	{
		this.entity2d = entity2d;
		this.entity3d = entity3d;
		this.model = model;
		this.path = path;
		
		pos = new Vector3f(0.0f);
		rot = new Vector3f(0.0f);
		indexFreed = false;
		dying = false;
		timeLeft = 0.0;
	}
	
	public void start() { isAlive = true; }
	
	public void stop() { isAlive = false; }
	
	public boolean isAlive() { return isAlive; }
	
	public Model3D getModel() { return model; }
	
	public Vector3f getPos() { return pos; }
	
	public Entity2D get2D() { return entity2d; }
	
	public Entity3D get3D() { return entity3d; }
	
	public void setPath(Path path) { this.path = path; }
	
	public void update(double dt)
	{
		if (!isAlive) return;
		
		if(!dying)
		{
			updateLogic(dt);
			
			path.getTime(pos, rot);
			
			entity2d.updatePos(pos, rot);
			entity3d.updatePos(pos, rot);
		}
		else if(timeLeft > 0)
		{
			timeLeft -= dt;
		}
		else if(timeLeft <= 0)
		{
			stop();
		}
		
		model.update(dt);
	}
	
	public abstract void updateLogic(double dt);
}