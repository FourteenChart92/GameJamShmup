package data.entities.ships;

import org.joml.*;

import graphics.models.*;

import game.*;
import game.two.*;
import game.three.*;

import data.entities.projectiles.*;

import java.lang.Math;

import static game.Game.*;
import static game.STGTools.*;

public class BigLaserGuy extends Ship {
	
	Laser laserA, laserB;
	
	public BigLaserGuy(Vector3f pos) {
		
		super(
			new Entity2D(
				new Vector2f(pos.x, pos.z),
				new Hitbox2D(new Vector2f(pos.x, pos.z), 0.0f, 35.0f, 25.0f)
			),
			new Entity3D(pos, new Hitbox3D(pos, new Vector3f(0.0f), 5.0f, 5.0f, 5.0f)),
			decoder().importModel("popcorn/popcorn.rsr"),
			null, 1000
		);
		
		this.pos = pos;
		
		float pitch = -pointTo(pos, player().getPos()).x;
		laserA = new Laser(pos, new Vector3f(pitch, (float) Math.toRadians(90), 0.0f), new Vector3f(2.5f, 2.5f, 40.0f));
		laserB = new Laser(pos, new Vector3f(pitch, (float) Math.toRadians(-90), 0.0f), new Vector3f(2.5f, 2.5f, 40.0f));
		laserA.start(); laserB.start();
		projectiles().add(laserA); projectiles().add(laserB);
		
		this.path = new BigLaserGuyPath(laserA, laserB);
		
		model.setAnimation(new BigLaserGuyAnimation(pos));
		
	}
	
	@Override
	public void updateLogic(double dt) {}
	
}

class BigLaserGuyPath extends Path {
	
	Laser laserA, laserB;
	
	public BigLaserGuyPath(Laser laserA, Laser laserB) {
		this.laserA = laserA;
		this.laserB = laserB;
	}
	
	@Override
	public void getTime(Vector3f pos, Vector3f rot, double dt) {
		
		if (t < 5.0) pos.z += scrollSpeed() * dt;
		
	}
	
}

class BigLaserGuyAnimation extends Animation {
	
	Vector3f pos;
	
	public BigLaserGuyAnimation(Vector3f pos) {
		super(null, Double.MAX_VALUE); 
		this.pos = pos;
	}
	
	@Override
	public Matrix4f getTransform(String name) {
		
		if (name.equals("popcorn"))
			return new Matrix4f().translate(pos).rotate((float) Math.PI, 0.0f, 1.0f, 0.0f).scale(5.0f, 5.0f, 5.0f);
		
		return new Matrix4f();
		
	}
	
}